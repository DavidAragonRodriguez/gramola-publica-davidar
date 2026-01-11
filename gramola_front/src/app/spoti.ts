import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment'; 

@Injectable({
  providedIn: 'root'
})
export class SpotiService {

  private spotiV1Url = environment.spotifyApiUrl;
  public spotiToken: string = '';
  public queue: any[] = []; // Cola local de canciones para mostrar en pantalla

  constructor(private http: HttpClient) {}

  // --- LLAMADA A TU BACKEND ---
  // Intercambia el código temporal por el Token real.
  // Lo hacemos a través del backend para no exponer el Client Secret en el navegador.
  getAuthorizationToken(code: string): Observable<any> {
    const userJson = sessionStorage.getItem('user');
    let email = '';
    
    if (userJson) {
      const user = JSON.parse(userJson);
      email = user.email;
    }
    
    const url = `${environment.backUrl}/spoti/getAuthorizationToken?code=${code}&email=${email}`;
    return this.http.get(url, { withCredentials: true });
  }

  // Helper para añadir la cabecera de autorización a las peticiones de Spotify
  private getHeaders() {
    return new HttpHeaders({
      'Authorization': `Bearer ${sessionStorage.getItem("spotiToken")}`
    });
  }

  // --- LLAMADAS DIRECTAS A SPOTIFY ---
  
  // Buscar canciones por nombre
  searchTracks(query: string): Observable<any> {
    const url = `${this.spotiV1Url}/search?q=${encodeURIComponent(query)}&type=track&limit=10`;
    return this.http.get<any>(url, { headers: this.getHeaders() });
  }

  // Obtener las playlists del usuario
  getPlaylists(): Observable<any> {
    const url = `${this.spotiV1Url}/me/playlists`;
    return this.http.get<any>(url, { headers: this.getHeaders() });
  }

  // Ver dónde está sonando la música
  getDevices() : Observable<any> {
    const url = `${this.spotiV1Url}/me/player/devices`;
    return this.http.get<any>(url, { headers: this.getHeaders() });
  }

  // Ver la cola de reproducción oficial de Spotify
  getCurrentPlayList() : Observable<any> {
    const url = `${this.spotiV1Url}/me/player/queue`;
    return this.http.get<any>(url, { headers: this.getHeaders() });
  }

  // Ver qué está sonando ahora mismo
  getCurrentlyPlaying() : Observable<any> {
    const url = `${this.spotiV1Url}/me/player/currently-playing`;
    return this.http.get<any>(url, { headers: this.getHeaders() });
  }

  // Transferir la reproducción a otro dispositivo
  selectDevice(id: any){
    const url = `${this.spotiV1Url}/me/player/play?device_id=${id}`;
    return this.http.put(url, {}, { headers: this.getHeaders(), responseType: 'text' } );
  }

  // Añadir una canción a la cola de Spotify
  playSong(trackUri: string, deviceId: string) {
    const url = `${this.spotiV1Url}/me/player/queue?device_id=${deviceId}&uri=${trackUri}`;
    return this.http.post(url, null, {
      headers: this.getHeaders(),
      responseType: 'text'
    });
  }

  // Reproducir una Playlist entera (cambiar el contexto)
  playContext(contextUri: string, deviceId: string) {
    const url = `${this.spotiV1Url}/me/player/play?device_id=${deviceId}`;
    const body = { context_uri: contextUri };
    return this.http.put(url, body, {
      headers: this.getHeaders(),
      responseType: 'text'
    });
  }

  // --- GESTIÓN DE LA COLA EN BASE DE DATOS (TU BACKEND) ---
  
  // Avisar al backend de que una canción ya ha sonado (para quitarla de la lista de pendientes)
  markAsPlayed(uri: string): Observable<any> {
    const url = `${environment.backUrl}/payments/markAsPlayed`;
    return this.http.post(url, { uri: uri }, { withCredentials: true });
  }

  // Pedir al backend las canciones que han pagado los clientes y están esperando sonar
  getPendingSongs(): Observable<any> {
    const url = `${environment.backUrl}/payments/getPendingSongs`;
    return this.http.get<any>(url, { withCredentials: true });
  }
}
