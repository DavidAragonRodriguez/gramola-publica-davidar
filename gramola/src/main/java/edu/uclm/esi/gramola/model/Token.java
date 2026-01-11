package edu.uclm.esi.gramola.model;

import java.util.*;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entidad que representa un "ticket" de seguridad de un solo uso.
 * Se utiliza para operaciones sensibles donde necesitamos verificar la
 * identidad del usuario fuera de la aplicación, como:
 * 1. Confirmar el email al registrarse.
 * 2. Recuperar la contraseña olvidada.
 */
@Entity
public class Token {

    // Identificador único del token.
    // Usamos UUID (Universally Unique Identifier) para generar cadenas aleatorias y
    // largas. Al ser tan largo y aleatorio, es imposible que un hacker lo adivine
    // probando suerte.
    @Id
    @Column(length = 36)
    private String id;

    // Fecha y hora (en milisegundos) de cuando se creó.
    // Útil si quisiéramos hacer que caduquen a las 24h (aunque ahora no lo estemos
    // validando).
    private long creationTime;

    // Fecha y hora de cuando se usó. Si es 0, significa que aún no se ha usado.
    private long useTime = 0;

    public Token() {
        // Al crear un token, generamos su ID aleatorio automáticamente
        this.id = UUID.randomUUID().toString();
        this.creationTime = System.currentTimeMillis();
    }

    // Método para "gastar" el token.
    // Se llama cuando el usuario hace clic en el enlace del email.
    public void use() {
        this.useTime = System.currentTimeMillis();
    }

    // Comprueba si el token ya ha sido gastado.
    // Esto evita ataques de repetición (que alguien use el mismo enlace de
    // recuperación 2 veces).
    public boolean isUsed() {
        return this.useTime > 0;
    }

    // --- GETTERS Y SETTERS ---

    public String getId() {
        return this.id;
    }

    public long getCreationTime() {
        return this.creationTime;
    }

    public long getUseTime() {
        return this.useTime;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setCreationTime(long creationTime) {
        this.creationTime = creationTime;
    }

    public void setUseTime(long useTime) {
        this.useTime = useTime;
    }

}
