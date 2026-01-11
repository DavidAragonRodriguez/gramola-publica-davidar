package edu.uclm.esi.gramola.model;

/**
 * DTO (Data Transfer Object) para el Usuario.
 * * ¿Por qué usamos esto?
 * Por seguridad: La entidad 'User' tiene datos muy sensibles como la contraseña
 * ('pwd') y el secreto de Spotify ('clientSecret'). No queremos que esos datos
 * viajen nunca al navegador del cliente (frontend).
 * * Esta clase actúa como un filtro: copiamos solo los datos que el
 * frontend necesita para pintar la pantalla (nombre, precio, token de
 * música...) y dejamos los secretos guardados en el servidor.
 */
public class UserDTO {

    // Datos básicos para mostrar en el perfil o cabecera
    private String email;
    private String bar;

    // El Client ID es público (es como el nombre de usuario de la app en Spotify),
    // así que se puede enviar. El Client Secret NO está aquí.
    private String clientId;

    private long price;

    // Geolocalización para pintar el mapa en el frontend
    private String address;
    private double latitude;
    private double longitude;

    // Firma (imagen) y el Token de Spotify
    private String signature;
    private SpotiToken spotiToken;

    public UserDTO() {
    }

    /**
     * Método estático que convierte un User completo (peligroso)
     * en un UserDTO (seguro).
     * * @param user El usuario completo sacado de la base de datos.
     * 
     * @return El objeto seguro listo para enviar al frontend.
     */
    public static UserDTO fromUser(User user) {
        UserDTO dto = new UserDTO();

        // Copiamos los datos inofensivos
        dto.setEmail(user.getEmail());
        dto.setBar(user.getBar());
        dto.setClientId(user.getClientId());
        dto.setPrice(user.getPrice());

        dto.setAddress(user.getAddress());
        dto.setLatitude(user.getLatitude());
        dto.setLongitude(user.getLongitude());

        dto.setSignature(user.getSignature());

        dto.setSpotiToken(user.getSpotiToken());

        return dto;
    }

    // --- GETTERS Y SETTERS ---

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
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

    public SpotiToken getSpotiToken() {
        return spotiToken;
    }

    public void setSpotiToken(SpotiToken spotiToken) {
        this.spotiToken = spotiToken;
    }
}
