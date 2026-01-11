import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  // URL base del backend
  private url = environment.backUrl + '/users'; 

  constructor(private http: HttpClient) {}

  // --- REFRESH DE SESIÓN ---
  // Este método se llama cuando el usuario vuelve de Spotify o recarga la página.
  // IMPORTANTE: 'withCredentials: true' obliga al navegador a enviar la cookie 'JSESSIONID'
  // al backend. Si el backend reconoce la cookie, nos devuelve los datos del usuario.
  refresh() {
    return this.http.post<any>(`${this.url}/refresh`, {}, { withCredentials: true });
  }
  
  // Registro de nuevo usuario (Bar)
  register(email: string, pwd: string, bar: string, clientId: string, clientSecret: string, price: number, address: string, lat: number, lon: number, signature: string) {
    const body = { 
      email: email, 
      pwd: pwd,
      bar: bar,
      clientId: clientId,
      clientSecret: clientSecret,
      price: price,
      address: address, 
      latitude: lat,    
      longitude: lon,
      signature: signature
    };
    // Enviamos los datos al backend para crear la cuenta y enviar el email de confirmación
    return this.http.post<void>(`${this.url}/register`, body);
  }

  // Inicio de sesión clásico
  login(email: string, pwd: string) {
    const body = { email, pwd };
    // Al hacer login, el backend nos "pegará" una cookie de sesión en el navegador
    // gracias a 'withCredentials: true'.
    return this.http.post<any>(`${this.url}/login`, body, { withCredentials: true });
  }

  // --- RECUPERACIÓN DE CONTRASEÑA ---
  
  // Paso 1: Pedir que nos envíen un email con el enlace
  requestPasswordRecovery(email: string) {
    return this.http.post<void>(`${this.url}/requestPasswordRecovery`, { email });
  }

  // Paso 2: Enviar la nueva contraseña junto con el token que venía en el email
  resetPassword(email: string, token: string, newPwd: string) {
    return this.http.post<void>(`${this.url}/resetPassword`, { email, token, newPwd });
  }
}
