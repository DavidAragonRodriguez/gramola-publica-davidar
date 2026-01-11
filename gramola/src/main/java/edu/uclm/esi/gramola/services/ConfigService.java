package edu.uclm.esi.gramola.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.uclm.esi.gramola.dao.ConfiguracionDao;
import edu.uclm.esi.gramola.model.Configuracion;

/**
 * Servicio encargado de gestionar la configuración global de la aplicación.
 * Centraliza el acceso a la tabla 'config', permitiendo obtener parámetros
 * como claves de API, precios base o URLs del sistema.
 */
@Service
public class ConfigService {

    @Autowired
    private ConfiguracionDao configDao;

    /**
     * Obtiene el precio base de la suscripción mensual del bar.
     * 
     * @return El valor en céntimos (int). Si no está configurado en BD, devuelve
     *         1000 (10€).
     */
    public int getSubscriptionPrice() {
        return configDao.findByClave("subscription_price")
                .map(Configuracion::getValorInt)
                .orElse(1000);
    }

    /**
     * Obtiene la Clave Pública de Stripe.
     * Esta clave NO es secreta, se usa en el frontend para generar el token de
     * tarjeta.
     * 
     * @return La clave pública o cadena vacía si no existe.
     */
    public String getStripePublicKey() {
        return configDao.findByClave("stripe_public_key")
                .map(Configuracion::getValorString)
                .orElse("");
    }
}
