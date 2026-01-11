package edu.uclm.esi.gramola.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import edu.uclm.esi.gramola.dao.ConfiguracionDao;
import edu.uclm.esi.gramola.dao.TokenDao;
import edu.uclm.esi.gramola.dao.UserDao;
import edu.uclm.esi.gramola.model.Configuracion;
import edu.uclm.esi.gramola.model.Token;
import edu.uclm.esi.gramola.model.User;
import edu.uclm.esi.gramola.util.PasswordUtils;

/**
 * Servicio que contiene toda la lógica de negocio de usuarios.
 * Aquí es donde se toman las decisiones: si la contraseña es correcta,
 * si el usuario ya existe, enviar emails, etc.
 */
@Service
public class UserService {

    @Autowired
    private UserDao userDao;

    @Autowired
    private TokenDao tokenDao;

    @Autowired
    private ConfiguracionDao configDao;

    @Autowired
    private JavaMailSender emailSender; // Componente de Spring para enviar correos

    /**
     * Registra un nuevo dueño de bar en la aplicación.
     * 1. Comprueba que no exista ya.
     * 2. Encripta la contraseña.
     * 3. Crea un token para validar el email.
     * 4. Guarda en BD y envía el correo.
     */
    public void register(String email, String pwd, String bar, String clientId, String clientSecret, long price,
            String address, double lat, double lon, String signature) {

        // Paso 1: Evitar duplicados
        Optional<User> existingUser = this.userDao.findById(email);
        if (existingUser.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }

        User user = new User();
        user.setEmail(email);

        // Paso 2: Nunca guardamos la contraseña tal cual. La encriptamos.
        user.setPwd(PasswordUtils.encryptPassword(pwd));

        user.setBar(bar);
        user.setClientId(clientId);
        user.setClientSecret(clientSecret);
        user.setPrice(price);

        // Geolocalización y Firma
        user.setAddress(address);
        user.setLatitude(lat);
        user.setLongitude(lon);
        user.setSignature(signature);

        // Paso 3: Crear el token de confirmación de cuenta
        Token token = new Token();
        user.setCreationToken(token);

        // Paso 4: Guardar y enviar email
        this.userDao.save(user);
        this.sendConfirmationEmail(email, bar, token.getId());
    }

    /**
     * Envía el email de confirmación en un hilo separado.
     * ¿Por qué 'new Thread'? Porque enviar un email tarda unos segundos.
     * Si no lo hiciéramos en otro hilo, el usuario se quedaría con la pantalla
     * congelada esperando a que Gmail, en el caso de prueba, responda.
     */
    private void sendConfirmationEmail(String email, String bar, String tokenId) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("gramolapractica@gmail.com");
        message.setTo(email);
        message.setSubject("Bienvenido a la Gramola - Confirma tu cuenta");

        // Obtenemos la URL del backend desde la configuración (o usamos localhost por
        // defecto)
        String backendUrl = configDao.findByClave("url_backend")
                .map(Configuracion::getValorString)
                .orElse("http://127.0.0.1:8080");

        // Construimos el enlace de confirmación
        String link = backendUrl + "/users/confirmToken/" + email + "?token=" + tokenId;

        message.setText("Hola " + bar + ",\n\n" +
                "Por favor, copia y pega el siguiente enlace en tu navegador para confirmar tu cuenta y proceder al pago:\n"
                + link);

        // Lanzamos el hilo secundario
        new Thread(() -> {
            try {
                emailSender.send(message);
            } catch (Exception e) {
                System.err.println("Error enviando email: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Lógica de inicio de sesión.
     * Verifica usuario, contraseña y si la cuenta está activada.
     */
    public User login(String email, String pwd) {
        // 1. Buscamos al usuario
        User user = this.userDao.findById(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Credenciales incorrectas"));

        // 2. Comparamos la contraseña enviada con la encriptada en BD
        if (!PasswordUtils.verifyPassword(pwd, user.getPwd())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Credenciales incorrectas");
        }

        // 3. Verificamos si ha confirmado su email (usado el token)
        if (user.getCreationToken() != null && !user.getCreationToken().isUsed()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Debes confirmar tu cuenta desde el email que te hemos enviado.");
        }

        return user;
    }

    /**
     * Valida el token cuando el usuario hace clic en el enlace del correo.
     */
    public void confirmToken(String email, String tokenId) {
        User user = this.userDao.findById(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Token token = user.getCreationToken();

        // Validaciones de seguridad del token
        if (!token.getId().equals(tokenId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token incorrecto");
        }

        if (token.isUsed()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El token ya se usó");
        }

        // Marcamos el token como usado (cuenta activada)
        token.use();
        this.tokenDao.save(token);
    }

    public User getUser(String email) {
        return this.userDao.findById(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public void delete(String email) {
        this.userDao.deleteById(email);
    }

    // --- RECUPERACIÓN DE CONTRASEÑA ---

    public void requestPasswordRecovery(String email) {
        User user = this.userDao.findById(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        // Generamos un nuevo token temporal para recuperar la cuenta
        Token recoveryToken = new Token();
        user.setRecoveryToken(recoveryToken);
        this.userDao.save(user);

        this.sendRecoveryEmail(user.getEmail(), recoveryToken.getId());
    }

    private void sendRecoveryEmail(String email, String tokenId) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("gramolapractica@gmail.com");
        message.setTo(email);
        message.setSubject("Gramola - Recuperación de contraseña");

        String frontendUrl = configDao.findByClave("url_frontend")
                .map(Configuracion::getValorString)
                .orElse("http://127.0.0.1:4200");

        String link = frontendUrl + "/reset-password?token=" + tokenId + "&email=" + email;

        message.setText("Hola,\n\n" +
                "Has solicitado recuperar tu contraseña. Copia y pega el siguiente enlace en tu navegador para establecer una nueva:\n"
                + link);

        new Thread(() -> {
            try {
                emailSender.send(message);
            } catch (Exception e) {
                System.err.println("Error enviando email de recuperación: " + e.getMessage());
            }
        }).start();
    }

    public void resetPassword(String email, String tokenId, String newPwd) {
        User user = this.userDao.findById(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Token token = user.getRecoveryToken();

        if (token == null || !token.getId().equals(tokenId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token de recuperación inválido");
        }

        if (token.isUsed()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este enlace de recuperación ya ha sido usado");
        }

        // Si todo es correcto, cambiamos la contraseña (encriptándola de nuevo)
        user.setPwd(PasswordUtils.encryptPassword(newPwd));
        token.use(); // Invalidamos el token para que no se pueda volver a usar

        this.userDao.save(user);
    }
}
