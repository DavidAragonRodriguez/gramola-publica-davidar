import { Component, Input, Output, EventEmitter, ChangeDetectorRef, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PaymentService } from '../../../payment'; 
import { TrackObject } from '../../../model/TrackObject'; 

// Declaramos Stripe globalmente (viene del index.html)
declare let Stripe: any;

/**
 * SUBCOMPONENTE: Modal de Pago de Canción.
 * Se encarga de gestionar el ciclo completo de pago de UNA canción específica.
 * Se abre cuando el usuario selecciona una canción en el buscador.
 */
@Component({
  selector: 'app-payment-modal',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './payment-modal.html',
  styleUrls: ['./payment-modal.css']
})
export class PaymentModalComponent implements OnChanges {
  
  // --- ENTRADAS (Desde MusicComponent) ---
  @Input() track?: TrackObject;           // La canción que se quiere pagar
  @Input() barPriceCentimos: number = 0;  // Precio actual del bar
  @Input() isOpen: boolean = false;       // Semáforo: ¿Se debe mostrar el modal?
  
  // --- SALIDAS ---
  @Output() close = new EventEmitter<void>(); // "Cierra la ventana"
  @Output() paymentSuccess = new EventEmitter<TrackObject>(); // "Pago OK, encola la canción"

  // Variables de Stripe
  stripe: any;
  elements: any;
  card: any;
  
  // Estados de la interfaz
  cardValid = false;
  cardError = '';
  procesandoPago = false;
  pagoExito = false;
  transactionDetails: any; // El "PaymentIntent" del backend

  constructor(
    private paymentService: PaymentService,
    private cd: ChangeDetectorRef
  ) {
    // Inicializamos Stripe al crear el componente (solo una vez)
    this.paymentService.getStripePublicKey().subscribe({
        next: (key) => { this.stripe = new Stripe(key); },
        error: (err) => console.error("Error Stripe Key", err)
    });
  }

  /**
   * DETECTOR DE CAMBIOS (Vital para modales)
   * ngOnChanges se ejecuta cada vez que cambia un @Input (como 'isOpen').
   * Si 'isOpen' pasa a true, significa que el usuario acaba de abrir el modal.
   */
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['isOpen'] && this.isOpen && this.track) {
        // Reiniciamos variables (borramos errores viejos)
        this.resetState();
        // Iniciamos el proceso de cobro (pedir intención al backend)
        this.startPaymentProcess();
    }
  }

  // Helper para mostrar precio bonito "0,50€"
  get barPriceDisplay(): string {
    return (this.barPriceCentimos / 100).toFixed(2).replace('.', ',') + '€';
  }

  resetState() {
      this.cardValid = false;
      this.cardError = '';
      this.procesandoPago = true; // Empieza cargando mientras contactamos al backend
      this.pagoExito = false;
      this.transactionDetails = null;
  }

  // FASE 1: PREPARAR PAGO (Backend)
  startPaymentProcess() {
    this.paymentService.prepaySong().subscribe({
        next: (response: any) => {
            this.transactionDetails = JSON.parse(response.body);
            this.procesandoPago = false; // Ya tenemos el intent, dejamos de cargar
            
            // TRUCO UI: setTimeout da tiempo a que el HTML muestre el div vacio
            // antes de que Stripe intente "montar" el formulario dentro.
            setTimeout(() => this.mountStripeCard(), 100);
        },
        error: (err: any) => {
            this.handleError("Error iniciando pago", err);
        }
    });
  }

  // FASE 1.5: PINTAR FORMULARIO TARJETA
  mountStripeCard() {
    if (!this.stripe) return;
    // Si ya había una tarjeta montada de antes, la desmontamos para evitar duplicados
    if (this.elements) { this.card.unmount(); }
    
    this.elements = this.stripe.elements();
    const style = {
      base: { color: "#32325d", fontFamily: 'Arial, sans-serif', fontSize: "16px", "::placeholder": { color: "#32325d" } },
      invalid: { color: "#fa755a", iconColor: "#fa755a" }
    };
    
    this.card = this.elements.create("card", { style: style });
    this.card.mount("#card-element-song"); // Inyección en el HTML
    
    // Escucha validación en tiempo real (mientras escribes números)
    this.card.on("change", (event: any) => {
      this.cardValid = event.complete; 
      this.cardError = event.error ? event.error.message : "";
      this.cd.detectChanges(); 
    });
  }

  // FASE 2: CONFIRMAR PAGO (Botón "Pagar X€")
  confirmPayment() {
    if (!this.cardValid || !this.track) return;
    this.procesandoPago = true;

    const trackToAdd = this.track; // Guardamos referencia local

    // A. Confirmamos con Stripe (Cobro)
    this.stripe.confirmCardPayment(this.transactionDetails.data.client_secret, {
        payment_method: { card: this.card }
    }).then((response: any) => {
        if (response.error) {
            this.cardError = response.error.message;
            this.procesandoPago = false;
            this.cd.detectChanges();
        } else {
            if (response.paymentIntent.status === 'succeeded') {
                // B. IMPORTANTE: Enriquecemos la respuesta con los metadatos de la canción
                // Esto es lo que permite al backend saber QUÉ canción guardar en la base de datos.
                response.songTitle = trackToAdd.name;
                response.songArtist = trackToAdd.artists?.[0]?.name;
                response.songUri = trackToAdd.uri;
                response.songImage = trackToAdd.album?.images?.[0]?.url || '';

                // C. Confirmamos al Backend (Guardar en base de datos)
                this.paymentService.confirm(response, this.transactionDetails.id).subscribe({
                    next: () => {
                        this.pagoExito = true;
                        // Esperamos 1.5s para que el usuario vea el check verde de éxito
                        setTimeout(() => {
                            this.paymentSuccess.emit(trackToAdd); // Avisamos al padre
                        }, 1500);
                    },
                    error: (err: any) => {
                        alert("Pago cobrado pero error en servidor: " + err);
                        this.closeModal();
                    }
                });
            }
        }
    });
  }

  closeModal() {
      this.close.emit(); // Cierra el modal sin hacer nada más
  }

  private handleError(context: string, err: any) {
    let mensaje = "Error desconocido";
    if (err.error?.message) mensaje = err.error.message;
    else if (err.message) mensaje = err.message;
    
    alert(`${context}: ${mensaje}`);
    this.closeModal();
  }
}
