package edu.uclm.esi.gramola.model;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/**
 * Entidad que guarda la "llave maestra" de Spotify.
 * Cuando un usuario conecta su cuenta de Spotify, la API nos devuelve un JSON
 * con estos datos. Los guardamos aquí para poder usarlos en el futuro (poner
 * música, buscar, etc.).
 */
@Entity
@Table(name = "spoti_token")
public class SpotiToken {

    // Identificador único interno para nuestra base de datos.
    @Id
    @Column(length = 36)
    private String id;

    // Access Token: Es el pase VIP temporal (dura 1 hora).
    // Usamos @Lob (Large Object) porque a veces estos tokens son cadenas de texto
    // muy largas y no caben en una columna de texto normal (VARCHAR 255).
    // @JsonProperty("access_token"): Sirve para que cuando recibamos el JSON de
    // Spotify que dice "access_token": "...", Java sepa guardarlo en esta variable
    // 'accessToken'.
    @Lob
    @JsonProperty("access_token")
    private String accessToken;

    // Tipo de token (normalmente "Bearer").
    @JsonProperty("token_type")
    private String tokenType;

    // Tiempo de vida del token en segundos (3600 segundos = 1 hora).
    @JsonProperty("expires_in")
    private int expiresIn;

    // Permisos que nos ha dado el usuario.
    @JsonProperty("scope")
    private String scope;

    // Cuando el Access Token caduca (a la hora), usamos este Refresh Token para
    // pedir uno nuevo.
    @Lob
    @JsonProperty("refresh_token")
    private String refreshToken;

    public SpotiToken() {
        // Generamos un ID único automáticamente al crear el objeto en memoria.
        this.id = UUID.randomUUID().toString();
    }

    // --- GETTERS Y SETTERS ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public int getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(int expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
