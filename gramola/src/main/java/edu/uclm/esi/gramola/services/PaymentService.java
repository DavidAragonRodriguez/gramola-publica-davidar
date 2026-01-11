package edu.uclm.esi.gramola.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

import org.json.JSONObject;

import edu.uclm.esi.gramola.dao.ConfiguracionDao;
import edu.uclm.esi.gramola.dao.StripeTransactionDao;
import edu.uclm.esi.gramola.dao.UserDao;
import edu.uclm.esi.gramola.model.Configuracion;
import edu.uclm.esi.gramola.model.StripeTransaction;
import edu.uclm.esi.gramola.model.User;

/**
 * Servicio encargado de hablar con la pasarela de pagos (Stripe).
 * Gestiona dos tipos de pagos:
 * 1. Suscripción: Lo que paga el dueño del bar por usar la app.
 * 2. Canciones: Lo que pagan los clientes por poner música.
 */
@Service
public class PaymentService {

    @Autowired
    private StripeTransactionDao dao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ConfiguracionDao configDao;

    /**
     * Prepara el pago de la suscripción mensual del bar.
     * El precio es fijo y viene de la configuración global de la BD.
     */
    public StripeTransaction prepay() throws StripeException {
        // Recuperamos la clave secreta de Stripe de la BD (nunca hardcodeada).
        String secretKey = configDao.findByClave("stripe_secret_key")
                .map(Configuracion::getValorString)
                .orElseThrow(() -> new RuntimeException("Falta la clave stripe_secret_key en BD"));

        Stripe.apiKey = secretKey;

        // Recuperamos el precio de suscripción
        long precioReal = configDao.findByClave("subscription_price")
                .map(Configuracion::getValorInt)
                .orElse(1000)
                .longValue();

        return createIntent(precioReal);
    }

    /**
     * Prepara el pago de una canción específica.
     * Aquí el precio NO es global, sino que depende de lo que haya configurado ESE
     * bar en concreto.
     */
    public StripeTransaction prepaySong(User barUser) throws StripeException {
        // 1. Aseguramos la clave de Stripe
        String secretKey = configDao.findByClave("stripe_secret_key")
                .map(Configuracion::getValorString)
                .orElseThrow(() -> new RuntimeException("Falta la clave stripe_secret_key en BD"));
        Stripe.apiKey = secretKey;

        // 2. Usamos el precio que configuró el dueño del bar
        long precioCancion = (long) (barUser.getPrice());

        // Validación de seguridad: Nadie puede poner canciones gratis o con precio
        // negativo. Si el precio está mal configurado, cobramos 50 céntimos.
        if (precioCancion <= 0)
            precioCancion = 50;

        return createIntent(precioCancion);
    }

    /**
     * Método auxiliar que contiene la lógica común de Stripe.
     * Crea un 'PaymentIntent' (intención de pago) en los servidores de Stripe.
     * Esto no cobra el dinero aún, solo "prepara" la operación.
     */
    private StripeTransaction createIntent(long amount) throws StripeException {
        PaymentIntentCreateParams createParams = new PaymentIntentCreateParams.Builder()
                .setCurrency("eur") // Moneda: Euros
                .setAmount(amount) // Cantidad en céntimos
                .build();

        // Llamada a la API de Stripe
        PaymentIntent intent = PaymentIntent.create(createParams);

        // Guardamos la respuesta cruda en nuestra BD para tener registro
        JSONObject transactionDetails = new JSONObject(intent.toJson());
        StripeTransaction st = new StripeTransaction();
        st.setData(transactionDetails);
        this.dao.save(st);

        return st;
    }

    /**
     * Finaliza la transacción en nuestra base de datos local.
     * Asocia el pago con el usuario que lo realizó (si tenemos esa info).
     */
    public void confirmTransaction(StripeTransaction transactionDetails, String userToken) {
        if (userToken != null && !userToken.isEmpty()) {
            User user = userDao.findByCreationToken(userToken);
            if (user != null) {
                StripeTransaction st = this.dao.findById(transactionDetails.getId()).get();
                st.setEmail(user.getEmail());
                this.dao.save(st);
            }
        }
    }
}
