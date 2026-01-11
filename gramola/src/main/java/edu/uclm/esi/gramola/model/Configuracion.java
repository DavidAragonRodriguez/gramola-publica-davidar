package edu.uclm.esi.gramola.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad que representa la tabla 'config' en la base de datos.
 * Sirve para guardar ajustes globales de la aplicación (como URLs, límites,
 * etc.) sin tener que "hardcodearlos" en el código.
 */
@Entity
@Table(name = "config")
public class Configuracion {

    // Identificador único de la fila en la base de datos.
    @Id
    private int id;

    // La 'clave' o nombre del ajuste (ej: "url_frontend", "precio_minimo").
    // Debe ser única para no repetir configuraciones.
    @Column(unique = true)
    private String clave;

    // Campo para guardar valores numéricos.
    // Usamos 'Integer' (objeto) en vez de 'int' (primitivo) para permitir valores
    // nulos (null) en caso de que esta configuración sea solo de texto.
    @Column(name = "valor_int")
    private Integer valorInt;

    // Campo para guardar valores de texto (ej: "http://localhost:4200").
    @Column(name = "valor_string")
    private String valorString;

    // Constructor vacío necesario para que JPA/Hibernate pueda crear instancias de
    // esta clase.
    public Configuracion() {
    }

    // --- GETTERS Y SETTERS ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Integer getValorInt() {
        return valorInt;
    }

    public void setValorInt(Integer valorInt) {
        this.valorInt = valorInt;
    }

    public String getValorString() {
        return valorString;
    }

    public void setValorString(String valorString) {
        this.valorString = valorString;
    }
}
