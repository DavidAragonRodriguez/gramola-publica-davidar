package edu.uclm.esi.gramola.services;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import edu.uclm.esi.gramola.dao.ConfiguracionDao;
import edu.uclm.esi.gramola.dao.UserDao;
import edu.uclm.esi.gramola.model.Configuracion;
import edu.uclm.esi.gramola.model.SpotiToken;
import edu.uclm.esi.gramola.model.User;

/**
 * Servicio encargado de la comunicación directa con la API de Spotify.
 * Su misión principal es realizar la autenticación OAuth2:
 * Intercambiar el código temporal que trae el usuario por un Token de Acceso
 * real.
 */
@Service
public class SpotiService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ConfiguracionDao configDao;

    /**
     * Método que realiza el intercambio de Código -> Token.
     * 
     * @param code  El código temporal que nos dio Spotify en el frontend.
     * @param email El email del usuario para saber de quién guardar el token.
     * @return El objeto SpotiToken con el access_token y refresh_token.
     */
    public SpotiToken getAuthorizationToken(String code, String email) {

        // 1. Buscamos al usuario para obtener sus credenciales de cliente
        User user = this.userService.getUser(email);
        String clientId = user.getClientId();
        String clientSecret = user.getClientSecret();

        // 2. Leemos las URLs de Spotify desde la base de datos (tabla 'config').
        // Si no están configuradas, usamos unos valores por defecto (orElse).
        String tokenUrl = configDao.findByClave("spotify_token_url")
                .map(Configuracion::getValorString)
                .orElse("https://accounts.spotify.com/api/token");

        String redirectUri = configDao.findByClave("spotify_redirect_uri")
                .map(Configuracion::getValorString)
                .orElse("http://127.0.0.1:4200/callback");

        // 3. Preparamos la petición HTTP (Request)
        // RestTemplate es la clase de Spring para hacer llamadas a otras APIs.
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // Autenticación básica:
        // Spotify requiere que enviemos "clientId:clientSecret" codificado en Base64 en
        // la cabecera.
        String pair = clientId + ":" + clientSecret;
        String encodedAuth = Base64.getEncoder().encodeToString(pair.getBytes(StandardCharsets.UTF_8));
        headers.add("Authorization", "Basic " + encodedAuth);

        // Cuerpo de la petición:
        // Enviamos el código, el tipo de permiso que pedimos y la URL de redirección.
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("code", code);
        body.add("grant_type", "authorization_code");
        body.add("redirect_uri", redirectUri);

        // Empaquetamos cabeceras y cuerpo en una entidad HTTP
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            // 4. Hacemos la llamada a Spotify
            // Le decimos que esperamos recibir un objeto de tipo 'SpotiToken.class'.
            ResponseEntity<SpotiToken> response = restTemplate.postForEntity(tokenUrl, request, SpotiToken.class);
            SpotiToken token = response.getBody();

            // 5. Si todo fue bien, guardamos el token en la BD vinculado al usuario.
            // Así no tendremos que pedirle permiso cada vez que quiera poner una canción.
            if (token != null) {
                user.setSpotiToken(token);
                this.userDao.save(user);
            }

            return token;

        } catch (Exception e) {
            System.err.println("Error conectando con Spotify: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error Spotify: " + e.getMessage());
        }
    }
}
