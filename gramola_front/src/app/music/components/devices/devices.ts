import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * SUBCOMPONENTE: Selector de Dispositivos.
 * Se encarga EXCLUSIVAMENTE de mostrar la lista de móviles/PCs donde Spotify está activo.
 * Sigue el patrón "Presentational Component":
 * - Recibe datos via @Input
 * - Emite eventos via @Output
 * - No llama a servicios directamente.
 */
@Component({
  selector: 'app-devices',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './devices.html',
  styleUrls: []
})
export class DevicesComponent {

  // --- ENTRADAS (Datos que vienen del padre MusicComponent) ---
  @Input() devices: any[] = []; // La lista de dispositivos cruda de Spotify
  @Input() error?: string;      // Si hubo un error al buscarlos, nos lo pasan aquí
  
  // --- SALIDAS (Eventos hacia el padre) ---
  // Cuando el usuario pulsa el botón de "Refrescar lista", emitimos este evento.
  // El componente Devices NO refresca nada, solo avisa al padre para que lo haga.
  @Output() refresh = new EventEmitter<void>();

  // Método que se ejecuta al hacer click en el botón del HTML
  onRefresh() {
    this.refresh.emit(); // Llama al padre para que busque dispositivos nuevos.
  }

  // --- LÓGICA VISUAL ---
  // Traduce los tipos técnicos de Spotify ("COMPUTER", "SMARTPHONE") a español bonito.
  // Al tenerlo aquí, limpiamos el HTML de lógica compleja.
  getDeviceTypeLabel(type: string): string {
    const t = type.toUpperCase(); 
    if (t === 'COMPUTER') return 'Ordenador';
    if (t === 'SMARTPHONE') return 'Móvil';
    if (t === 'SPEAKER') return 'Altavoz';
    if (t === 'TV') return 'Televisión';
    return type; // Si es otro raro, lo devolvemos tal cual
  }
}
