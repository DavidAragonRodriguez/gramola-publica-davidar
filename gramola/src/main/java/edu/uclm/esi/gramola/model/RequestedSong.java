package edu.uclm.esi.gramola.model;

import java.util.UUID;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Entidad que representa una canción que un cliente ha pagado y pedido en un
 * bar.
 */
@Entity
public class RequestedSong {

    // Identificador único de la petición (no de la canción en sí, sino del
    // "pedido").
    @Id
    private String id;

    // Datos de la canción (copiados de Spotify para no tener que consultarlos otra
    // vez).
    private String title;
    private String artist;
    private String uri; // El identificador de Spotify (ej: "spotify:track:54321...")
    private String image; // URL de la carátula del álbum

    // Fecha/Hora en milisegundos de cuándo se pidió.
    // Sirve para ordenar la cola: "el que paga antes, suena antes".
    private long date;

    // Estado de la canción:
    // false = Está en la cola esperando a sonar.
    // true = Ya ha sonado (se guarda en el historial pero no sale en la cola).
    private boolean played;

    // Relación "Muchos a Uno":
    // MUCHAS canciones pedidas pertenecen a UN solo Bar (User).
    @ManyToOne
    private User bar;

    public RequestedSong() {
        // Al crear la petición, le damos ID y fecha automáticamente.
        this.id = UUID.randomUUID().toString();
        this.date = System.currentTimeMillis();
        // Por defecto se crea "sin reproducir"
        this.played = false;
    }

    // Constructor práctico para crear la petición de una vez
    public RequestedSong(String title, String artist, String uri, String image, User bar) {
        this(); // Llama al constructor vacío para generar ID y fecha
        this.title = title;
        this.artist = artist;
        this.uri = uri;
        this.image = image;
        this.bar = bar;
    }

    // --- GETTERS Y SETTERS ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public boolean isPlayed() {
        return played;
    }

    public void setPlayed(boolean played) {
        this.played = played;
    }

    public User getBar() {
        return bar;
    }

    public void setBar(User bar) {
        this.bar = bar;
    }
}
