/**
 * Modelo de datos que representa una CANCIÓN (Track) de Spotify.
 * * ¿Por qué es tan largo?
 * Porque la API de Spotify devuelve muchísima información (mercados disponibles, restricciones, IDs externos...).
 * Mapeamos todo para tener autocompletado y seguridad de tipos en el resto de la app.
 */
export class TrackObject {
  constructor(
    public album: Album,
    public artists: Artist[],
    public available_markets: string[],
    public disc_number: number,
    public duration_ms: number,
    public explicit: boolean,
    public external_ids: ExternalIds,
    public external_urls: ExternalUrls,
    public href: string,
    public id: string,
    public is_playable: boolean,
    public linked_from: LinkedFrom | null,
    public restrictions: Restrictions | null,
    public name: string,
    public popularity: number,
    public preview_url: string | null,
    public track_number: number,
    public type: "track" | string,
    public uri: string,
    public is_local: boolean,
    // Propiedad extra (no de Spotify) para saber si está sonando en la app
    public is_playing?: boolean
  ) {}

  /**
   * PATRÓN FACTORY (Fábrica):
   * Recibe un objeto JSON crudo (posiblemente con campos nulos o raros)
   * y devuelve una instancia limpia y segura de TrackObject.
   * * Esto evita errores como "Cannot read property 'name' of undefined".
   */
  static fromJSON(json: any): TrackObject {
    return new TrackObject(
      Album.fromJSON(json.album), // Recursividad: Convertimos también el álbum
      Array.isArray(json.artists) ? json.artists.map(Artist.fromJSON) : [], // Convertimos la lista de artistas
      Array.isArray(json.available_markets) ? json.available_markets : [],
      json.disc_number,
      json.duration_ms,
      json.explicit,
      ExternalIds.fromJSON(json.external_ids),
      ExternalUrls.fromJSON(json.external_urls),
      json.href,
      json.id,
      Boolean(json.is_playable),
      json.linked_from ? LinkedFrom.fromJSON(json.linked_from) : null,
      json.restrictions ? Restrictions.fromJSON(json.restrictions) : null,
      json.name,
      json.popularity ?? 0, // Si viene null, ponemos 0
      json.preview_url ?? null,
      json.track_number,
      json.type,
      json.uri,
      Boolean(json.is_local)
    );
  }

  // Utilidad para convertir arrays enteros de canciones de una vez
  static fromJSONArray(arr: any[]): TrackObject[] {
    return Array.isArray(arr) ? arr.map(TrackObject.fromJSON) : [];
  }

  // Convierte nuestro objeto tipado de vuelta a un objeto plano (útil para enviar al backend)
  toJSON(): any {
    return {
      album: this.album.toJSON(),
      artists: this.artists.map(a => a.toJSON()),
      available_markets: this.available_markets,
      disc_number: this.disc_number,
      duration_ms: this.duration_ms,
      explicit: this.explicit,
      external_ids: this.external_ids.toJSON(),
      external_urls: this.external_urls.toJSON(),
      href: this.href,
      id: this.id,
      is_playable: this.is_playable,
      linked_from: this.linked_from?.toJSON() ?? null,
      restrictions: this.restrictions?.toJSON() ?? null,
      name: this.name,
      popularity: this.popularity,
      preview_url: this.preview_url,
      track_number: this.track_number,
      type: this.type,
      uri: this.uri,
      is_local: this.is_local
    };
  }
}

// ========== CLASES AUXILIARES (Dependencias) ==========
// Una canción no vive sola, depende de un Álbum, Artistas, URLs, etc.

export class Album {
  constructor(
    public album_type: string,
    public total_tracks: number,
    public available_markets: string[],
    public external_urls: ExternalUrls,
    public href: string,
    public id: string,
    public images: Image[], // Array de carátulas (grande, mediana, pequeña)
    public name: string,
    public release_date: string,
    public release_date_precision: "year" | "month" | "day" | string,
    public restrictions: Restrictions | null,
    public type: "album" | string,
    public uri: string,
    public artists: Artist[]
  ) {}

  static fromJSON(json: any): Album {
    return new Album(
      json.album_type,
      json.total_tracks,
      Array.isArray(json.available_markets) ? json.available_markets : [],
      ExternalUrls.fromJSON(json.external_urls),
      json.href,
      json.id,
      Array.isArray(json.images) ? json.images.map(Image.fromJSON) : [],
      json.name,
      json.release_date,
      json.release_date_precision,
      json.restrictions ? Restrictions.fromJSON(json.restrictions) : null,
      json.type,
      json.uri,
      Array.isArray(json.artists) ? json.artists.map(Artist.fromJSON) : []
    );
  }

  toJSON(): any {
    return {
      album_type: this.album_type,
      total_tracks: this.total_tracks,
      available_markets: this.available_markets,
      external_urls: this.external_urls.toJSON(),
      href: this.href,
      id: this.id,
      images: this.images.map(i => i.toJSON()),
      name: this.name,
      release_date: this.release_date,
      release_date_precision: this.release_date_precision,
      restrictions: this.restrictions?.toJSON() ?? null,
      type: this.type,
      uri: this.uri,
      artists: this.artists.map(a => a.toJSON())
    };
  }
}

export class Artist {
  constructor(
    public external_urls: ExternalUrls,
    public href: string,
    public id: string,
    public name: string,
    public type: "artist" | string,
    public uri: string
  ) {}

  static fromJSON(json: any): Artist {
    return new Artist(
      ExternalUrls.fromJSON(json.external_urls),
      json.href,
      json.id,
      json.name,
      json.type,
      json.uri
    );
  }

  toJSON(): any {
    return {
      external_urls: this.external_urls.toJSON(),
      href: this.href,
      id: this.id,
      name: this.name,
      type: this.type,
      uri: this.uri
    };
  }
}

export class ExternalUrls {
  constructor(public spotify: string) {}

  static fromJSON(json: any): ExternalUrls {
    return new ExternalUrls(json?.spotify ?? "");
  }

  toJSON(): any {
    return { spotify: this.spotify };
  }
}

export class Image {
  constructor(
    public url: string,
    public height: number | null,
    public width: number | null
  ) {}

  static fromJSON(json: any): Image {
    return new Image(json.url, json.height ?? null, json.width ?? null);
  }

  toJSON(): any {
    return { url: this.url, height: this.height, width: this.width };
  }
}

export class Restrictions {
  constructor(public reason: string) {}
  static fromJSON(json: any): Restrictions {
    return new Restrictions(json.reason ?? "");
  }
  toJSON(): any {
    return { reason: this.reason };
  }
}

export class ExternalIds {
  constructor(
    public isrc?: string,
    public ean?: string,
    public upc?: string
  ) {}

  static fromJSON(json: any): ExternalIds {
    return new ExternalIds(json?.isrc, json?.ean, json?.upc);
  }

  toJSON(): any {
    return {
      ...(this.isrc ? { isrc: this.isrc } : {}),
      ...(this.ean ? { ean: this.ean } : {}),
      ...(this.upc ? { upc: this.upc } : {}),
    };
  }
}

// Representa el objeto 'linked_from' (cuando una canción es un duplicado de otra región)
export class LinkedFrom {
  constructor(public raw: Record<string, unknown>) {}
  static fromJSON(json: any): LinkedFrom {
    return new LinkedFrom(json ?? {});
  }
  toJSON(): any {
    return this.raw;
  }
}
