package edu.uclm.esi.gramola.http;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.uclm.esi.gramola.model.SpotiToken;
import edu.uclm.esi.gramola.services.SpotiService;

import jakarta.servlet.http.HttpSession;

/**
 * Controlador que expone la funcionalidad de Spotify al Frontend.
 * Actúa como intermediario: recibe el código del navegador y se lo pasa al
 * servicio.
 */
@RestController
@RequestMapping("spoti")
// CORS Configurado: Permitimos credenciales para que no se pierda la sesión del
// usuario durante el proceso de conexión con Spotify.
@CrossOrigin(origins = { "http://localhost:4200", "http://127.0.0.1:4200" }, allowCredentials = "true")
public class SpotiController {

    @Autowired
    private SpotiService service;

    /**
     * Endpoint llamado desde el componente 'Callback' de Angular.
     * Recibe el 'code' que Spotify puso en la URL y el email del usuario.
     */
    @GetMapping("/getAuthorizationToken")
    public SpotiToken getAuthorizationToken(HttpSession session, @RequestParam String code,
            @RequestParam String email) {

        // Llamamos al servicio para que haga el trabajo de hablar con la API de Spotify
        SpotiToken token = this.service.getAuthorizationToken(code, email);

        // Devolvemos el token al frontend por si necesita guardarlo en sessionStorage,
        // aunque ya se ha guardado también en la BD del backend.
        return token;
    }
}
