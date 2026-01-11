package edu.uclm.esi.gramola.http;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

import edu.uclm.esi.gramola.dao.ConfiguracionDao;
import edu.uclm.esi.gramola.model.Configuracion;
import edu.uclm.esi.gramola.model.User;
import edu.uclm.esi.gramola.model.UserDTO;
import edu.uclm.esi.gramola.services.UserService;

import jakarta.servlet.http.HttpSession;

/**
 * Controlador REST que expone las operaciones de Usuario a Internet (al
 * Frontend).
 * Gestiona el Registro, Login, Refresco de sesión y confirmación de cuentas.
 */
@RestController
@RequestMapping("users")
// @CrossOrigin permite que Angular (puerto 4200) hable con Spring (puerto 8080)
// sin errores de seguridad.
// allowCredentials = "true" es vital para que las cookies de sesión funcionen.
@CrossOrigin(origins = { "http://localhost:4200", "http://127.0.0.1:4200" }, allowCredentials = "true")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ConfiguracionDao configDao;

    /**
     * Método crítico para solucionar problemas de redirección (especialmente en
     * Chrome).
     * Permite al frontend recuperar los datos del usuario logueado usando la cookie
     * de sesión, sin necesidad de volver a enviar la contraseña.
     */
    @PostMapping("/refresh")
    public UserDTO refresh(HttpSession session) {
        // 1. Recuperamos el usuario de la memoria del servidor (HttpSession)
        User sessionUser = (User) session.getAttribute("user");

        if (sessionUser == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No hay sesión activa");
        }

        // 2. Buscamos la versión más reciente en BD (por si se actualizó el token de
        // Spotify)
        User freshUser = this.userService.getUser(sessionUser.getEmail());

        // 3. Actualizamos la sesión en memoria para mantenerla viva
        session.setAttribute("user", freshUser);

        // 4. Devolvemos el DTO (limpio de contraseñas) al frontend
        return UserDTO.fromUser(freshUser);
    }

    @PostMapping("/register")
    public void register(@RequestBody Map<String, Object> info) {
        // Extraemos los datos del JSON que envía Angular
        String email = info.get("email").toString();
        String pwd = info.get("pwd").toString();
        String bar = info.get("bar").toString();
        String clientId = info.get("clientId").toString();
        String clientSecret = info.get("clientSecret").toString();

        // Parseo seguro del precio (con valor por defecto 0 si falla)
        long price;
        try {
            price = Long.parseLong(info.get("price").toString());
        } catch (NumberFormatException e) {
            price = 0;
        }

        // Validación básica de negocio
        if (price < 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio por canción debe ser de al menos 50 céntimos.");
        }

        // Manejo de coordenadas y dirección
        String address = "";
        double lat = 0.0;
        double lon = 0.0;

        if (info.get("address") != null) {
            address = info.get("address").toString();
        }

        try {
            if (info.get("latitude") != null) {
                lat = Double.parseDouble(info.get("latitude").toString());
            }
            if (info.get("longitude") != null) {
                lon = Double.parseDouble(info.get("longitude").toString());
            }
        } catch (NumberFormatException e) {
            System.err.println("Error parseando coordenadas: " + e.getMessage());
        }

        String signature = null;
        if (info.get("signature") != null) {
            signature = info.get("signature").toString();
        }

        // Llamamos al servicio para realizar el registro real
        this.userService.register(email, pwd, bar, clientId, clientSecret, price, address, lat, lon, signature);
    }

    @PostMapping("/login")
    public UserDTO login(HttpSession session, @RequestBody Map<String, Object> info) {
        String email = info.get("email").toString();
        String pwd = info.get("pwd").toString();

        // 1. Verificamos credenciales en el servicio
        User user = this.userService.login(email, pwd);

        // 2. Guardamos el usuario completo en la sesión del servidor (seguro)
        session.setAttribute("user", user);

        // 3. Devolvemos solo los datos seguros (UserDTO) al navegador
        return UserDTO.fromUser(user);
    }

    /**
     * Endpoint al que llega el usuario cuando hace clic en el enlace del email.
     * Valida el token y luego redirige al usuario a la pantalla de pago de Angular.
     */
    @GetMapping("/confirmToken/{email}")
    public RedirectView confirmToken(@PathVariable String email, @RequestParam String token) {
        try {
            this.userService.confirmToken(email, token);
        } catch (Exception e) {
            System.err.println("Aviso al confirmar token: " + e.getMessage());
        }

        // Calculamos la URL del frontend para redirigir
        String baseUrlFrontend = configDao.findByClave("url_frontend")
                .map(Configuracion::getValorString)
                .orElse("http://127.0.0.1:4200");

        String urlFrontend = baseUrlFrontend + "/payment?token=" + token + "&email=" + email;

        // RedirectView hace que el navegador salte a la nueva URL automáticamente
        return new RedirectView(urlFrontend);
    }

    @DeleteMapping("/delete")
    public void delete(@RequestParam String email) {
        this.userService.delete(email);
    }

    // --- MÉTODOS DE RECUPERACIÓN DE CONTRASEÑA ---

    @PostMapping("/requestPasswordRecovery")
    public void requestPasswordRecovery(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        this.userService.requestPasswordRecovery(email);
    }

    @PostMapping("/resetPassword")
    public void resetPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String token = body.get("token");
        String newPwd = body.get("newPwd");
        this.userService.resetPassword(email, token, newPwd);
    }
}
