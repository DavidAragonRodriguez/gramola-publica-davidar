package edu.uclm.esi.gramola.http;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import edu.uclm.esi.gramola.services.PaymentService;
import edu.uclm.esi.gramola.model.StripeTransaction;
import edu.uclm.esi.gramola.model.User;

import edu.uclm.esi.gramola.dao.RequestedSongDao;
import edu.uclm.esi.gramola.model.RequestedSong;

import jakarta.servlet.http.HttpSession;

/**
 * Controlador que gestiona todo el ciclo de vida del dinero y la música:
 * 1. Preparar el pago (Prepay).
 * 2. Confirmar que se ha pagado (Confirm).
 * 3. Añadir la canción a la cola si se pagó bien.
 * 4. Gestionar qué canciones ya han sonado.
 */
@RestController
@RequestMapping("payments")
@CrossOrigin(origins = { "http://localhost:4200", "http://127.0.0.1:4200" }, allowCredentials = "true")
public class PaymentsController {

    @Autowired
    private PaymentService service;

    @Autowired
    private RequestedSongDao songDao;

    // --- FASE 1: PREPARAR EL PAGO ---

    // Prepara el pago de suscripción
    @GetMapping("/prepay")
    public StripeTransaction prepay(HttpSession session) {
        try {
            StripeTransaction transactionDetails = this.service.prepay();
            // Guardamos los detalles en la sesión del servidor para validarlos luego.
            // Esto evita que un usuario manipule el ID de transacción en el navegador.
            session.setAttribute("transactionDetails", transactionDetails);
            return transactionDetails;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // Prepara el pago de una canción
    @GetMapping("/prepaySong")
    public StripeTransaction prepaySong(HttpSession session) {
        try {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No hay sesión de bar activa");
            }
            StripeTransaction transactionDetails = this.service.prepaySong(user);
            session.setAttribute("transactionDetails", transactionDetails);
            return transactionDetails;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // --- FASE 2: CONFIRMAR EL PAGO Y AÑADIR A LA COLA ---

    @PostMapping("/confirm")
    public void confirm(HttpSession session, @RequestBody Map<String, Object> finalData) {
        // 1. Recuperamos la transacción que guardamos en sesión en el paso anterior
        StripeTransaction transactionDetails = (StripeTransaction) session.getAttribute("transactionDetails");
        if (transactionDetails == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No hay transacción pendiente");
        }

        // 2. Extraemos los datos DE LA SESIÓN (lo que nosotros generamos)
        JSONObject jso = new JSONObject(transactionDetails.getData());
        String sentTransactionId = transactionDetails.getId();
        String sentClientSecret = jso.getString("client_secret");

        // 3. Extraemos los datos QUE ENVÍA EL USUARIO (lo que dice Stripe)
        JSONObject jsoFinalData = new JSONObject(finalData);
        String userToken = jsoFinalData.optString("token", null);
        String receivedTransactionId = jsoFinalData.getString("transactionId");
        String receivedClientSecret = jsoFinalData.getJSONObject("paymentIntent").getString("client_secret");

        // 4. SEGURIDAD: Verificamos que coinciden.
        // Si el usuario intenta colar un ID falso, fallará aquí.
        if (sentTransactionId.equals(receivedTransactionId) && sentClientSecret.equals(receivedClientSecret)) {

            // Confirmamos en BBDD
            this.service.confirmTransaction(transactionDetails, userToken);

            // --- FASE 3: GUARDAR LA CANCIÓN (Solo si el pago fue OK) ---
            if (jsoFinalData.has("songTitle")) {
                String title = jsoFinalData.getString("songTitle");
                String artist = jsoFinalData.getString("songArtist");
                String uri = jsoFinalData.optString("songUri", "");
                String image = jsoFinalData.optString("songImage", "");

                // Recuperamos al dueño del bar de la sesión para saber en qué cola poner la
                // canción
                User bar = (User) session.getAttribute("user");

                if (bar != null) {
                    RequestedSong song = new RequestedSong(title, artist, uri, image, bar);
                    this.songDao.save(song);
                    System.out.println("Canción pagada y encolada: " + title);
                }
            }
        }
        // Limpiamos la transacción de la sesión para que no se pueda reusar
        session.removeAttribute("transactionDetails");
    }

    // --- FASE 4: MANTENIMIENTO DE LA COLA ---

    /**
     * Marca una canción como "reproducida" para que salga de la cola.
     * Incluye una lógica de "Limpieza de Zombies".
     */
    @PostMapping("/markAsPlayed")
    public void markAsPlayed(HttpSession session, @RequestBody Map<String, String> body) {
        User user = (User) session.getAttribute("user");
        if (user != null && body.containsKey("uri")) {
            String uri = body.get("uri");

            // 1. Buscamos la canción actual en BBDD
            RequestedSong currentSong = songDao.findFirstByBarAndUriAndPlayedFalse(user, uri);

            if (currentSong != null) {
                // A. La marcamos como reproducida
                currentSong.setPlayed(true);
                songDao.save(currentSong);
                System.out.println("Canción marcada como sonada: " + currentSong.getTitle());

                // B. LIMPIEZA EN CASCADA ("ZOMBIES")
                // ¿Qué pasa si el dueño del bar saltó 3 canciones manualmente en Spotify?
                // Esas 3 canciones se quedarían "atascadas" en la BBDD como "no reproducidas"
                // y bloquearían la cola.
                // SOLUCIÓN: Buscamos todas las canciones antiguas (anteriores a 'currentSong')
                // que sigan marcadas como false, y las forzamos a true.
                List<RequestedSong> zombies = songDao.findByBarAndPlayedFalseAndDateLessThan(user,
                        currentSong.getDate());

                if (!zombies.isEmpty()) {
                    System.out.println("Limpiando " + zombies.size() + " canciones zombies saltadas...");
                    for (RequestedSong z : zombies) {
                        z.setPlayed(true);
                        songDao.save(z);
                    }
                }
            }
        }
    }

    @GetMapping("/getPendingSongs")
    public List<RequestedSong> getPendingSongs(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null)
            return new ArrayList<>();
        // Devuelve la lista ordenada por fecha (FIFO: First In, First Out)
        return songDao.findByBarAndPlayedFalseOrderByDateAsc(user);
    }
}
