import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { PaymentService } from '../payment';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

// Declaramos que existe una variable global 'Stripe' (viene del script de index.html)
declare let Stripe: any;

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './payment.html',
  styleUrl: './payment.css'
})
export class PaymentComponent implements OnInit {

  // Objeto principal de Stripe
  stripe: any;
  
  // Datos de la transacción
  transactionDetails: any; // Aquí guardaremos el "PaymentIntent" que nos da el backend
  token?: string;          // Token de usuario (si venimos del registro)
  precioCentimos = 0; 
  
  // Estados de la interfaz
  pagado = false; 
  procesando = false;
  cardValid = false;
  cardError = '';
  
  // Elementos visuales de Stripe (el input de tarjeta)
  elements: any;
  card: any;

  constructor(
    private paymentService: PaymentService, 
    private router: Router,
    // ChangeDetectorRef: Herramienta de Angular para forzar la actualización de la pantalla
    // a veces necesaria porque Stripe se ejecuta "fuera" de Angular.
    private cd: ChangeDetectorRef 
  ) { }

  ngOnInit(): void {
    // 1. Recuperamos el token de la URL (si venimos del email de confirmación)
    const params = this.router.parseUrl(this.router.url).queryParams;
    this.token = params['token'];

    // 2. Preguntamos al backend cuánto cuesta la suscripción
    this.paymentService.getSubscriptionPrice().subscribe({
      next: (precio) => { this.precioCentimos = precio; },
      error: () => { this.precioCentimos = 1000; } // Por defecto: 10€
    });

    // 3. SEGURIDAD: Pedimos la Clave Pública de Stripe al backend.
    // No la ponemos 'hardcodeada' aquí para poder cambiarla desde la base de datos sin recompilar.
    this.paymentService.getStripePublicKey().subscribe({
      next: (key) => {
        console.log("Clave Stripe recibida OK");
        // Inicializamos Stripe con la clave que nos acaba de llegar
        this.stripe = new Stripe(key);
      },
      error: (err) => {
        console.error("Error cargando clave Stripe", err);
        alert("Error crítico: No se pudo obtener la configuración de pagos.");
      }
    });
  }

  // Getter para mostrar el precio bonito (ej: "10,00") en el HTML
  get precioEuros(): string {
    return (this.precioCentimos / 100).toFixed(2).replace('.', ',');
  }

  // PASO 1: PREPARAR EL PAGO (Botón "Pagar")
  prepay() {
    this.procesando = true;
    
    // Llamamos al backend: "Oye, quiero pagar". El backend crea un PaymentIntent.
    this.paymentService.prepay().subscribe({
      next: (response: any) => {
        // Guardamos los detalles técnicos que nos devuelve Stripe (Client Secret, ID, etc.)
        this.transactionDetails = JSON.parse(response.body);
        this.procesando = false;
        
        // Usamos setTimeout(0) para dar tiempo a Angular a pintar el div #card-element
        // antes de intentar montar el formulario de Stripe dentro.
        setTimeout(() => this.mountStripeCard(), 0);
      },
      error: (error: any) => {
        alert("Error iniciando pago: " + (error.error?.message || error));
        this.procesando = false;
      },
    });
  }

  // Monta el formulario oficial de tarjeta de Stripe (el iframe seguro)
  mountStripeCard() {
    if (this.card) return; // Si ya existe, no lo creamos otra vez

    this.elements = this.stripe.elements();
    
    // Estilos para que el input de Stripe se parezca a nuestra app
    const style = {
      base: {
        color: "#32325d", fontFamily: 'Arial, sans-serif',
        fontSmoothing: "antialiased", fontSize: "16px",
        "::placeholder": { color: "#32325d" }
      },
      invalid: {
        fontFamily: 'Arial, sans-serif', color: "#fa755a",
        iconColor: "#fa755a"
      }
    };
    
    this.card = this.elements.create("card", { style: style });
    this.card.mount("#card-element"); // Lo inyectamos en el HTML
    
    // Escuchamos cambios (si el usuario escribe mal la tarjeta)
    this.card.on("change", (event: any) => {
      this.cardValid = event.complete; 
      this.cardError = event.error ? event.error.message : "";
      this.cd.detectChanges(); // Forzamos a Angular a mostrar el error si lo hay
    });
  }

  // PASO 2: CONFIRMAR EL PAGO (Botón "Confirmar Pago")
  pay() {
    if (!this.cardValid) return;

    this.procesando = true;
    
    // Función mágica de Stripe: Envía los datos de la tarjeta directamente a sus servidores.
    this.stripe.confirmCardPayment(this.transactionDetails.data.client_secret, {
      payment_method: {
        card: this.card
      }
    }).then((response: any) => {
      if (response.error) {
        // Falló (fondos insuficientes, tarjeta caducada...)
        this.cardError = response.error.message;
        this.procesando = false;
        this.cd.detectChanges();
      } else {
        // ¡Éxito! Stripe dice que el dinero está asegurado.
        if (response.paymentIntent.status === 'succeeded') {
          this.pagado = true;
          // Avisamos a nuestro backend para que active la cuenta
          this.confirmarEnBackend(response);
        }
      }
    });
  }

  // PASO 3: AVISAR AL BACKEND
  confirmarEnBackend(paymentResponse: any) {
    this.paymentService.confirm(paymentResponse, this.transactionDetails.id, this.token!).subscribe({
      next: () => {
        // Redirigimos al login tras 2 segundos para que el usuario vea el mensaje de éxito
        setTimeout(() => {
           this.router.navigate(["/login"]);
        }, 2000);
      },
      error: (error: any) => {
        alert("Error confirmando en servidor: " + error);
        this.procesando = false; 
      }
    });
  }
}
