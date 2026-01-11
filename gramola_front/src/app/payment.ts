import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  
  private baseUrl = environment.backUrl;

  constructor(private client: HttpClient) { }

  // Obtiene cuánto cuesta la suscripción mensual (Configuración global del Backend)
  getSubscriptionPrice(): Observable<number> {
    return this.client.get<number>(`${this.baseUrl}/config/subscription-price`);
  }

  // Obtiene la clave pública de Stripe necesaria para pintar el formulario de tarjeta
  getStripePublicKey(): Observable<string> {
    return this.client.get(`${this.baseUrl}/config/stripe-public-key`, { responseType: 'text' });
  }

  // --- FASE 1: PREPARAR PAGO (SUSCRIPCIÓN) ---
  // Avisamos al backend de que queremos pagar. El backend habla con Stripe
  // y nos devuelve un "PaymentIntent" (una especie de contrato borrador).
  prepay(): Observable<any> {
    return this.client.get(`${this.baseUrl}/payments/prepay`, {
      withCredentials: true, // Necesario para saber qué usuario está pagando
      observe: 'response',
      responseType: 'text'
    });
  }

  // --- FASE 1: PREPARAR PAGO (CANCIÓN) ---
  // Igual que el anterior, pero para pagar una canción suelta.
  // El precio aquí lo decide el dueño del bar.
  prepaySong(): Observable<any> {
    return this.client.get(`${this.baseUrl}/payments/prepaySong`, {
      withCredentials: true,
      observe: 'response',
      responseType: 'text'
    });
  }

  // --- FASE 2: CONFIRMAR PAGO ---
  // Una vez que el usuario ha metido su tarjeta en el frontend y Stripe ha dicho "OK",
  // enviamos los detalles al backend para que registre la transacción y active la canción/cuenta.
  confirm(response : any, transactionId : string, token? : string) : Observable<any> {
    response.transactionId = transactionId;
    if(token) response.token = token; // Token de usuario (si venimos de registro)
    
    return this.client.post<any>(`${this.baseUrl}/payments/confirm`, response, {
      observe: 'response',
      withCredentials: true
    });
  }
}
