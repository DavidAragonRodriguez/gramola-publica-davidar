import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router'; 
import { FormsModule } from '@angular/forms'; 
import { SpotiService } from '../spoti';
import { PlayList } from '../model/PlayList';
import { TrackObject } from '../model/TrackObject';
import { PaymentService } from '../payment';

// Importamos los 4 sub-componentes (Divide y vencerás)
import { PaymentModalComponent } from './components/payment-modal/payment-modal';
import { DevicesComponent } from './components/devices/devices';
import { SearchComponent } from './components/search/search';
import { PlaylistsComponent } from './components/playlists/playlists';

@Component({
  selector: 'app-music',
  standalone: true,
  // Importamos los módulos y los componentes hijos para usarlos en el HTML
  imports: [CommonModule, FormsModule, PaymentModalComponent, DevicesComponent, SearchComponent, PlaylistsComponent],
  templateUrl: './music.html',
  styleUrl: './music.css'
})
export class MusicComponent implements OnInit, OnDestroy { 

  // Datos de Spotify
  devices: any[] = [];
  currentDevice: any;
  playlists: PlayList[] = [];
  
  // Estado de la reproducción actual
  currentTrack?: TrackObject;
  currentContextUri: string = '';

  // Semáforos para modales (Ventanas emergentes)
  logoutModalOpen = false;
  paymentModalOpen = false;
  duplicateSongModalOpen = false; // Aviso: "¡Esa canción ya está en la cola!"
  
  // Modal de Playlist (Confirmación de cambio de música)
  playlistModalOpen = false;
  pendingPlaylist?: PlayList;

  // Datos para el proceso de pago
  selectedTrack?: TrackObject; // La canción que el usuario quiere pagar
  barPriceCentimos = 0;        // Precio configurado por el propietario

  // Usuario actual (Propietario del bar)
  currentUser: any;

  // Mensajes de error para las distintas secciones
  deviceError?: string;
  playlistError?: string;
  currentPlaylistError?: string;
  songError?: string;

  // El "Temporizador" para actualizar la pantalla automáticamente
  private updateTimer: any;

  constructor(
    public spoti: SpotiService, 
    private paymentService: PaymentService,
    private router: Router,
    private cd: ChangeDetectorRef
  ) {}

  /**
   * INICIO DEL COMPONENTE
   * Carga datos iniciales y arranca el "bucle de actualización".
   */
  ngOnInit(): void {
    // 1. Carga inicial de datos
    this.getDevices();
    this.getPlaylists();
    this.getCurrentPlayList();

    // 2. POLLING (Bucle infinito seguro)
    // Cada 5 segundos (5000ms), preguntamos a Spotify qué está sonando.
    // Esto es necesario porque Spotify no nos envía notificaciones (WebSockets) en tiempo real.
    this.updateTimer = setInterval(() => {
      this.getCurrentPlayList();
    }, 5000);

    // 3. Recuperamos datos del usuario (precio, firma, etc.) de la memoria
    const userJson = sessionStorage.getItem('user');
    if (userJson) {
        const user = JSON.parse(userJson);
        this.barPriceCentimos = user.price || 0; 
        this.currentUser = user;
    }
  }

  /**
   * DESTRUCCIÓN DEL COMPONENTE
   * Muy importante: Limpiamos el temporizador para que no siga ejecutándose
   * en segundo plano si el usuario cierra sesión o cambia de página.
   */
  ngOnDestroy(): void {
    if (this.updateTimer) {
      clearInterval(this.updateTimer);
    }
  }

  // ============================================================
  // LÓGICA DE PLAYLISTS (Cambiar la música ambiente)
  // ============================================================

  // Paso 1: El usuario hace clic en una lista. Abrimos modal de confirmación.
  playPlaylist(playlist: PlayList) {
    this.pendingPlaylist = playlist; 
    this.playlistModalOpen = true;   
  }

  // Paso 2a: Cancelar
  cancelSwitchPlaylist() {
      this.playlistModalOpen = false;
      this.pendingPlaylist = undefined;
  }

  // Paso 2b: Confirmar -> Llamamos a Spotify
  confirmSwitchPlaylist() {
      if (this.pendingPlaylist) {
          this.executePlayPlaylist(this.pendingPlaylist);
      }
      this.cancelSwitchPlaylist();
  }

  private executePlayPlaylist(playlist: PlayList) {
    // Buscamos dónde reproducir (Dispositivo activo o el último usado)
    const activeDevice = this.devices.find(d => d.is_active);
    const deviceId = activeDevice ? activeDevice.id : sessionStorage.getItem("currentDeviceId");

    if (!deviceId) {
        alert("No se detecta dispositivo activo. Dale al play en Spotify primero.");
        return;
    }

    // Ordenamos a Spotify cambiar el contexto (poner la playlist entera)
    this.spoti.playContext(playlist.uri, deviceId).subscribe({
        next: () => {
            this.currentContextUri = playlist.uri;
            // Esperamos un segundo para recargar la cola visualmente
            setTimeout(() => this.getCurrentPlayList(), 1000);
        },
        error: (err: any) => {
            alert("Error al iniciar playlist: " + this.translateError(err));
        }
    });
  }

  // ============================================================
  // LÓGICA DE PAGO Y COLA (El Negocio)
  // ============================================================

  // Paso 1: El usuario elige una canción en el buscador
  initiatePayment(track: TrackObject) {
    // VALIDACIÓN: Evitar duplicados.
    // Si la canción ya está en la cola y además está pagada (isPaid), no dejamos repetirla.
    const isPaidAndPending = this.spoti.queue.find(t => 
        (t.id === track.id || t.uri === track.uri) && (t as any).isPaid === true
    );

    if (isPaidAndPending) {
        this.duplicateSongModalOpen = true; 
        return; 
    }

    this.selectedTrack = track;
    this.paymentModalOpen = true; // Abrimos la pasarela de pago (Stripe)
  }

  closePaymentModal() {
    this.paymentModalOpen = false;
    this.selectedTrack = undefined;
  }

  closeDuplicateSongModal() {
    this.duplicateSongModalOpen = false;
  }

  // Paso 2: El pago ha sido exitoso (evento del hijo PaymentModal)
  onPaymentSuccess(track: TrackObject) {
    this.addSongToQueue(track);
    this.closePaymentModal();
  }

  // Paso 3: Añadir la canción pagada a la cola real de Spotify
  addSongToQueue(track: TrackObject) {
    this.songError = undefined;
    
    // Gestión robusta de dispositivos:
    const activeDevice = this.devices.find(d => d.is_active);
    if (!activeDevice) { sessionStorage.removeItem("currentDeviceId"); }

    let deviceId = sessionStorage.getItem("currentDeviceId");
    
    if(!deviceId) {
      if (activeDevice) {
         deviceId = activeDevice.id;
         sessionStorage.setItem("currentDeviceId", deviceId!);
      } else {
         alert("No se detecta ningún dispositivo reproduciendo música.\n\nPor favor, abre Spotify en tu móvil/PC y dale al play.");
         return;
      }
    }
    
    // Llamada a la API de Spotify: "Añadir a la cola"
    this.spoti.playSong(track.uri, deviceId!).subscribe({
      next: () => {
        // TRUCO VISUAL: La añadimos manualmente a nuestra lista local
        // para que el usuario la vea al instante (sin esperar al polling).
        (track as any).isPaid = true; 
        this.spoti.queue.unshift(track); // .unshift() la pone al principio (o al final, según lógica)
      },
      error: (err: any) => {
        // Error común 404: El dispositivo se durmió
        if (err.status === 404) {
             alert("Error de Spotify: Dispositivo inactivo.\n\nDale al play en tu Spotify manualmente.");
             sessionStorage.removeItem("currentDeviceId");
             this.getDevices(); 
        } else {
             this.songError = this.translateError(err);
             alert(this.songError); 
        }
      }
    });
  }

  // ============================================================
  // UTILIDADES (Logout, Errores, Cargas)
  // ============================================================

  requestLogout() { this.logoutModalOpen = true; }
  cancelLogout() { this.logoutModalOpen = false; }
  confirmLogout() {
    this.logoutModalOpen = false;
    sessionStorage.clear(); // Borramos sesión del navegador
    this.router.navigate(['/']); // Vuelta al inicio
  }

  // Traductor de errores técnicos a humano
  private translateError(err: any): string {
    const msg = err.error?.error?.message || err.message || "Error desconocido";
    if (msg.includes("The access token expired")) return "Sesión caducada.";
    if (msg.includes("No active device found")) return "No se ha encontrado dispositivo activo.";
    return msg; 
  }

  // Carga lista de dispositivos (Móvil, PC, etc.)
  getDevices() {
    this.deviceError = undefined;
    this.spoti.getDevices().subscribe({
      next: (result: any) => { 
        this.devices = result.devices; 
        this.currentDevice = this.devices.find(d => d.is_active);
        if (this.devices.length === 0) this.deviceError = "No se detectan dispositivos.";
      },
      error: (err: any) => { this.deviceError = this.translateError(err); }
    });
  }

  getPlaylists() {
    this.playlistError = undefined;
    this.spoti.getPlaylists().subscribe({
      next: (result: any) => {
        this.playlists = [];
        if (result && result.items) {
            for (let item of result.items) this.playlists.push(PlayList.fromJSON(item));
        }
      },
      error: (err: any) => { this.playlistError = this.translateError(err); }
    });
  }

  /**
   * EL NÚCLEO DEL POLLING
   * Esta función se llama cada 5 segundos.
   * 1. Obtiene la cola oficial de Spotify.
   * 2. Detecta qué canción está sonando.
   * 3. Marca la canción sonando como "reproducida" en nuestra BBDD.
   * 4. Llama a 'loadPendingSongs' para fusionar las canciones pagadas.
   */
  getCurrentPlayList() {
    this.currentPlaylistError = undefined;
    this.spoti.getCurrentPlayList().subscribe({
      next: (result: any) => {
        this.spoti.queue = []; // Limpiamos para reconstruir
        
        if (result.context) {
            this.currentContextUri = result.context.uri;
        }

        // A. ¿Qué suena ahora?
        if (result.currently_playing) {
            this.currentTrack = TrackObject.fromJSON(result.currently_playing);
            
            // Si está sonando, avisamos al backend para que la quite de "pendientes"
            // y limpie las canciones "zombies" anteriores.
            if (this.currentTrack && this.currentTrack.uri) {
                this.spoti.markAsPlayed(this.currentTrack.uri).subscribe({
                    next: () => {}, 
                    error: (e: any) => console.error("Error marcando como played", e)
                });
            }
        }

        // B. Cola Oficial de Spotify
        if (result && result.queue) {
            for (let item of result.queue) {
                if (item.type != 'track') continue;
                let track = TrackObject.fromJSON(item);
                
                // Evitamos duplicar la canción que ya está sonando
                const isCurrent = this.currentTrack && this.currentTrack.id === track.id;
                const alreadyExists = this.spoti.queue.find(t => t.id === track.id);
                
                if (!isCurrent && !alreadyExists) this.spoti.queue.push(track);
            }
        }
        // C. Fusión con base de datos (Canciones pagadas)
        this.loadPendingSongs();
      },
      error: (err: any) => { 
          console.warn("Error al refrescar:", err);
      }
    });
  }

  /**
   * FUSIÓN DE COLAS
   * Spotify a veces tarda en actualizar su cola pública.
   * Nosotros leemos nuestra base de datos para ver qué canciones se han pagado
   * y las "inyectamos" en la lista visual marcándolas con 'isPaid = true'.
   * Así el cliente ve que su canción está en cola, aunque Spotify aún no lo sepa.
   */
  loadPendingSongs() {
    this.spoti.getPendingSongs().subscribe({
        next: (songs: any[]) => {
            if (songs && songs.length > 0) {
                songs.forEach(song => {
                    // Reconstruimos el objeto TrackObject desde los datos de base de datos
                    const track: any = {
                        id: song.id,
                        name: song.title,
                        uri: song.uri,
                        artists: [{ name: song.artist }],
                        album: { images: [{ url: song.image }] },
                        isPaid: true // Marca visual (icono moneda)
                    };
                    
                    // Si no está en la lista visual, la añadimos
                    const exists = this.spoti.queue.find((t: any) => t.uri === track.uri);
                    if (!exists) {
                        this.spoti.queue.push(track); 
                    } else {
                        // Si ya estaba (porque Spotify ya la indexó), solo la marcamos como pagada
                        (exists as any).isPaid = true;
                    }
                });
            }
        },
        error: (err: any) => console.warn("Error cargando pendientes de base de datos", err)
    });
  }
}
