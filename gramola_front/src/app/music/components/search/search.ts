import { Component, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SpotiService } from '../../../spoti';
import { TrackObject } from '../../../model/TrackObject';

/**
 * SUBCOMPONENTE: Buscador de Canciones.
 * Permite al usuario escribir texto, buscar en la API de Spotify
 * y seleccionar una canción para añadirla a la cola (pagando).
 */
@Component({
  selector: 'app-search',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './search.html',
  styleUrls: []
})
export class SearchComponent {

  searchQuery: string = '';       // Lo que escribe el usuario
  searchResults: TrackObject[] = []; // La lista de canciones encontradas
  searchError?: string;           // Mensaje si no encontramos nada

  // --- EVENTO DE SALIDA ---
  // Cuando el usuario hace clic en una canción, la emitimos hacia arriba (al padre).
  // El Buscador NO decide qué pasa con la canción (si se paga o se reproduce),
  // solo dice: "El usuario ha elegido ESTA canción".
  @Output() trackSelected = new EventEmitter<TrackObject>();

  constructor(private spoti: SpotiService) {}

  /**
   * Lógica de búsqueda conectada con el servicio de Spotify.
   */
  search() {
    // Validación: No buscamos si el texto está vacío o son solo espacios
    if (!this.searchQuery.trim()) return;
    
    this.searchError = undefined;
    
    // Llamada a la API
    this.spoti.searchTracks(this.searchQuery).subscribe({
        next: (res: any) => {
            this.searchResults = [];
            
            // Mapeo de datos: Convertimos el JSON crudo en objetos TrackObject
            if (res.tracks && res.tracks.items) {
                this.searchResults = res.tracks.items.map((item: any) => TrackObject.fromJSON(item));
            }
            
            // Feedback si no hay resultados
            if (this.searchResults.length === 0) {
                this.searchError = "No se encontraron resultados.";
            }
        },
        error: (err: any) => {
            this.searchError = "Error en la búsqueda.";
            console.error(err);
        }
    });
  }

  /**
   * Se ejecuta al hacer clic en una canción de la lista de resultados.
   */
  onSelect(track: TrackObject) {
    this.trackSelected.emit(track);
  }
}
