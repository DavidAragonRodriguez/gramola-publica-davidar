package edu.uclm.esi.gramola.http;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.uclm.esi.gramola.services.ConfigService;

/**
 * Controlador que expone configuraciones públicas al Frontend.
 * Sirve para que Angular sepa cosas como el precio de la suscripción o la clave
 * pública de Stripe sin tenerlas "hardcodeadas" en el código TypeScript.
 */
@RestController
@RequestMapping("config")
@CrossOrigin(origins = { "http://localhost:4200", "http://127.0.0.1:4200" })
public class ConfigController {

    // Inyectamos el servicio.
    @Autowired
    private ConfigService configService;

    // Devuelve el precio base que cuesta poner una canción (en céntimos).
    @GetMapping("/subscription-price")
    public int getSubscriptionPrice() {
        // Delegamos la lógica al servicio
        return this.configService.getSubscriptionPrice();
    }

    // Devuelve la clave pública de Stripe necesaria para pintar el formulario.
    @GetMapping("/stripe-public-key")
    public String getStripePublicKey() {
        // Delegamos la lógica al servicio
        return this.configService.getStripePublicKey();
    }
}
