package edu.uclm.esi.gramola.model;

import java.util.Map;
import java.util.UUID;

import org.json.JSONObject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entidad para guardar el registro de los pagos realizados con Stripe.
 * Actúa como una "factura" o log de auditoría. Si un usuario reclama un pago,
 * aquí tenemos la prueba cruda de la respuesta que nos dio Stripe.
 */
@Entity
public class StripeTransaction {

    // Identificador único de la transacción en nuestra base de datos.
    @Id
    @Column(length = 36)
    private String id;

    // Aquí guardamos TODOS los datos que nos devuelve Stripe en formato JSON.
    // Usamos 'columnDefinition = "json"' para que, si la base de datos lo soporta,
    // lo guarde de forma eficiente y no como un simple texto.
    @Column(columnDefinition = "json")
    private String data;

    // El email del usuario que hizo el pago.
    private String email;

    public StripeTransaction() {
        // Generamos un ID único al crear el registro.
        this.id = UUID.randomUUID().toString();
    }

    // --- GETTERS Y SETTERS ---

    public String getId() {
        return id;
    }

    /**
     * Convierte el texto JSON guardado en la base de datos a un Mapa de Java
     * para que sea fácil leer los datos (ej: map.get("amount")).
     */
    public Map<String, Object> getData() {
        return new JSONObject(this.data).toMap();
    }

    public String getEmail() {
        return email;
    }

    /**
     * Recibe el objeto JSON crudo de Stripe y lo convierte a String
     * para guardarlo en la base de datos.
     */
    public void setData(JSONObject jsoData) {
        this.data = jsoData.toString();
    }

    // Setter alternativo por si ya tenemos el String
    public void setData(String data) {
        this.data = data;
    }

    public void setEmail(String email) {
        this.email = email;
    }

}
