/**
 * Modelo de datos para las LISTAS DE REPRODUCCIÓN (Playlists).
 * Nos permite mostrar la lista de "Tus Playlists" en la pantalla principal.
 */
export class PlayList {
  collaborative: boolean;
  description: string;
  external_urls: ExternalUrls;
  href: string;
  id: string;
  images: Image[];
  name: string;
  owner: Owner;
  public: boolean;
  snapshot_id: string;
  tracks: Tracks; // Información resumen (ej: total: 50 canciones)
  type: string;
  uri: string; // El identificador para ponerla a sonar (context_uri)
  primary_color: string | null;

  // Constructor privado: Obligamos a usar 'fromJSON' para crear instancias
  private constructor(
    collaborative: boolean,
    description: string,
    external_urls: ExternalUrls,
    href: string,
    id: string,
    images: Image[],
    name: string,
    owner: Owner,
    isPublic: boolean,
    snapshot_id: string,
    tracks: Tracks,
    type: string,
    uri: string,
    primary_color: string | null
  ) {
    this.collaborative = collaborative;
    this.description = description;
    this.external_urls = external_urls;
    this.href = href;
    this.id = id;
    this.images = images;
    this.name = name;
    this.owner = owner;
    this.public = isPublic;
    this.snapshot_id = snapshot_id;
    this.tracks = tracks;
    this.type = type;
    this.uri = uri;
    this.primary_color = primary_color;
  }

  /**
   * Método Factoría estático.
   * Transforma el JSON de la API en una instancia válida de PlayList.
   */
  static fromJSON(json: any): PlayList {
    return new PlayList(
      json.collaborative,
      json.description,
      ExternalUrls.fromJSON(json.external_urls),
      json.href,
      json.id,
      (json.images || []).map((img: any) => Image.fromJSON(img)), // Mapeo seguro de imágenes
      json.name,
      Owner.fromJSON(json.owner),
      json.public,
      json.snapshot_id,
      Tracks.fromJSON(json.tracks),
      json.type,
      json.uri,
      json.primary_color
    );
  }
}

// --- SUB-CLASES AUXILIARES ---

export class ExternalUrls {
  spotify: string;

  private constructor(spotify: string) {
    this.spotify = spotify;
  }

  static fromJSON(json: any): ExternalUrls {
    return new ExternalUrls(json.spotify);
  }
}

export class Image {
  url: string;
  height: number | null;
  width: number | null;

  private constructor(url: string, height: number | null, width: number | null) {
    this.url = url;
    this.height = height;
    this.width = width;
  }

  static fromJSON(json: any): Image {
    return new Image(json.url, json.height, json.width);
  }
}

// El dueño de la playlist
export class Owner {
  external_urls: ExternalUrls;
  href: string;
  id: string;
  type: string;
  uri: string;
  display_name: string;

  private constructor(
    external_urls: ExternalUrls,
    href: string,
    id: string,
    type: string,
    uri: string,
    display_name: string
  ) {
    this.external_urls = external_urls;
    this.href = href;
    this.id = id;
    this.type = type;
    this.uri = uri;
    this.display_name = display_name;
  }

  static fromJSON(json: any): Owner {
    return new Owner(
      ExternalUrls.fromJSON(json.external_urls),
      json.href,
      json.id,
      json.type,
      json.uri,
      json.display_name
    );
  }
}

// Resumen de canciones (no las canciones en sí, sino el contador)
export class Tracks {
  href: string;
  total: number;

  private constructor(href: string, total: number) {
    this.href = href;
    this.total = total;
  }

  static fromJSON(json: any): Tracks {
    return new Tracks(json.href, json.total);
  }
}
