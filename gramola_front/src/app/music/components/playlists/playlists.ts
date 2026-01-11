import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PlayList } from '../../../model/PlayList';

/**
 * SUBCOMPONENTE: Listado de Playlists.
 * Muestra la columna izquierda con todas las listas de reproducción del usuario.
 */
@Component({
  selector: 'app-playlists',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './playlists.html',
  styleUrls: []
})
export class PlaylistsComponent {

  // --- DATOS DE ENTRADA (Vienen del padre) ---
  @Input() playlists: PlayList[] = []; // La lista de playlists a pintar
  @Input() currentContextUri: string = ''; // ¿Qué lista está sonando ahora? (Para pintarla en verde)
  @Input() error?: string; // Si falló la carga, mostramos este error

  // --- EVENTOS DE SALIDA (Avisan al padre) ---
  
  // 1. Cuando el usuario hace clic en una playlist para reproducirla
  @Output() playlistSelected = new EventEmitter<PlayList>();
  
  // 2. Cuando el usuario pulsa el botón de "Recargar listas"
  @Output() refresh = new EventEmitter<void>();

  /**
   * Se ejecuta al hacer clic en una fila de la lista.
   * Emite el objeto 'PlayList' entero hacia arriba.
   */
  onSelect(pl: PlayList) {
    this.playlistSelected.emit(pl);
  }

  /**
   * Se ejecuta al hacer clic en el botón de refrescar (icono).
   */
  onRefresh() {
    this.refresh.emit();
  }
}
