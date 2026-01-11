package edu.uclm.esi.gramola.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;

/**
 * Entidad principal que representa al Usuario (Dueño del local) en la BD.
 * Contiene toda la información vital: login, configuración de Spotify,
 * geolocalización del bar y sus tokens de seguridad.
 */
@Entity
@Table(name = "user")
public class User {

    // El email actúa como Clave Primaria.
    // No puede haber dos usuarios con el mismo correo.
    @Id
    @Column(length = 100)
    private String email;

    // Contraseña del usuario en la Gramola (se guarda encriptada, nunca en texto
    // plano).
    private String pwd;

    // Nombre comercial del establecimiento.
    private String bar;

    // --- CREDENCIALES DE SPOTIFY ---
    // Son como el "usuario" y "contraseña" de tu aplicación ante Spotify.
    // Necesarios para poder pedir permiso para reproducir música.
    @Column(name = "client_id")
    private String clientId;

    @Column(name = "client_secret")
    private String clientSecret;

    // Precio que cobra el bar por poner una canción (en céntimos).
    private long price;

    // Campo para gestión de sesión interna (si se usaran cookies propias).
    private String gramolaCookie;

    // --- GEOLOCALIZACIÓN ---
    // Datos para situar el bar en el mapa
    private String address;
    private double latitude;
    private double longitude;

    // --- TOKENS Y RELACIONES ---
    // Usamos @OneToOne con CascadeType.ALL para que los tokens "vivan y mueran" con
    // el usuario.
    // Si borras al usuario, se borran sus tokens automáticamente para no dejar
    // basura en la BD.

    // Token para verificar el email al registrarse.
    @OneToOne(cascade = CascadeType.ALL)
    private Token creationToken;

    // El objeto que guarda el Access Token y Refresh Token que nos da Spotify.
    @OneToOne(cascade = CascadeType.ALL)
    private SpotiToken spotiToken;

    // Token temporal para cuando se pide recuperar contraseña.
    @OneToOne(cascade = CascadeType.ALL)
    private Token recoveryToken;

    // Firma del usuario (el dibujo que hace en el registro).
    // Usamos LONGTEXT porque la imagen viaja codificada en Base64, lo que genera
    // una cadena de texto gigante que no cabe en un campo de texto normal.
    @Column(columnDefinition = "LONGTEXT")
    private String signature;

    // Constructor vacío requerido por el framework JPA/Hibernate.
    public User() {
    }

    // --- GETTERS Y SETTERS ---

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPwd() {
        return pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }

    public String getBar() {
        return bar;
    }

    public void setBar(String bar) {
        this.bar = bar;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public Token getCreationToken() {
        return creationToken;
    }

    public void setCreationToken(Token creationToken) {
        this.creationToken = creationToken;
    }

    public SpotiToken getSpotiToken() {
        return spotiToken;
    }

    public void setSpotiToken(SpotiToken spotiToken) {
        this.spotiToken = spotiToken;
    }

    public String getGramolaCookie() {
        return gramolaCookie;
    }

    public void setGramolaCookie(String gramolaCookie) {
        this.gramolaCookie = gramolaCookie;
    }

    public Token getRecoveryToken() {
        return recoveryToken;
    }

    public void setRecoveryToken(Token recoveryToken) {
        this.recoveryToken = recoveryToken;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}
