import { Component, ViewChild, ElementRef, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserService } from '../user';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register implements AfterViewInit {
  // Datos del formulario
  email?: string;
  pwd1?: string;
  pwd2?: string;
  bar?: string;
  
  clientId?: string;
  clientSecret?: string;
  price?: number;

  // Geolocalización (se rellenan automáticamente al buscar dirección)
  address?: string;
  latitude: number = 0;
  longitude: number = 0;

  // --- VARIABLES CANVAS (FIRMA) ---
  // @ViewChild nos permite acceder al elemento <canvas> del HTML desde aquí.
  @ViewChild('canvasElement') canvasRef!: ElementRef<HTMLCanvasElement>;
  private ctx!: CanvasRenderingContext2D; // El "pincel" para dibujar
  private isDrawing = false;
  private lastX = 0;
  private lastY = 0;
  // ------------------------

  // Estados de la interfaz
  registroOK = false;
  errorMessage = '';
  
  // Visibilidad de contraseñas
  mostrarSecret = false;
  mostrarPwd1 = false;
  mostrarPwd2 = false;

  constructor(private service: UserService) {}

  toggleSecret() { this.mostrarSecret = !this.mostrarSecret; }
  togglePwd1()   { this.mostrarPwd1 = !this.mostrarPwd1; }
  togglePwd2()   { this.mostrarPwd2 = !this.mostrarPwd2; }

  /**
   * INICIALIZACIÓN DEL CANVAS
   * Usamos ngAfterViewInit en lugar de ngOnInit porque necesitamos que el HTML 
   * ya esté pintado para poder capturar el elemento <canvas>.
   */
  ngAfterViewInit() {
    const canvas = this.canvasRef.nativeElement;
    this.ctx = canvas.getContext('2d')!;
    this.ctx.lineJoin = 'round'; // Trazos redondeados
    this.ctx.lineCap = 'round';
    this.ctx.lineWidth = 3;      // Grosor del boli
    this.ctx.strokeStyle = '#000'; // Color negro
  }

  // --- LÓGICA DE DIBUJO ---
  // Detecta cuándo el usuario hace clic para empezar a pintar
  startDrawing(event: MouseEvent) {
    this.isDrawing = true;
    const rect = this.canvasRef.nativeElement.getBoundingClientRect();
    // Calculamos la posición exacta del ratón dentro del canvas
    this.lastX = event.clientX - rect.left;
    this.lastY = event.clientY - rect.top;
  }

  // Dibuja una línea mientras se mueve el ratón
  draw(event: MouseEvent) {
    if (!this.isDrawing) return;
    const rect = this.canvasRef.nativeElement.getBoundingClientRect();
    const currentX = event.clientX - rect.left;
    const currentY = event.clientY - rect.top;

    this.ctx.beginPath();
    this.ctx.moveTo(this.lastX, this.lastY); // Desde donde estaba
    this.ctx.lineTo(currentX, currentY);     // Hasta donde está ahora
    this.ctx.stroke();                       // Pinta la línea

    this.lastX = currentX;
    this.lastY = currentY;
  }

  stopDrawing() {
    this.isDrawing = false;
    this.ctx.beginPath(); // Reseteamos el trazo
  }

  clearCanvas() {
    const canvas = this.canvasRef.nativeElement;
    this.ctx.clearRect(0, 0, canvas.width, canvas.height);
  }
  // -------------------------

  /**
   * CONEXIÓN CON API DE MAPAS (Nominatim / OpenStreetMap)
   * Se llama cuando el usuario termina de escribir la dirección (evento blur).
   */
  buscarCoordenadas() {
    if (!this.address) {
      this.latitude = 0;
      this.longitude = 0;
      return;
    }

    // Llamada a una API pública y gratuita para obtener coordenadas
    fetch(`https://nominatim.openstreetmap.org/search?q=${this.address}&format=json&limit=1`)
      .then(response => response.json())
      .then(data => {
        if (data && data.length > 0) {
          this.latitude = parseFloat(data[0].lat);
          this.longitude = parseFloat(data[0].lon);
          console.log(`Coordenadas encontradas: ${this.latitude}, ${this.longitude}`);
        } else {
          console.warn("No se encontraron coordenadas para esta dirección.");
          this.latitude = 0;
          this.longitude = 0;
        }
      })
      .catch(err => console.error("Error buscando coordenadas:", err));
  }

  registrar() {
    this.errorMessage = '';
    this.registroOK = false;

    // --- VALIDACIONES ---
    if (!this.email || !this.pwd1 || !this.pwd2 || !this.bar || !this.clientId || !this.clientSecret || this.price === null || this.price === undefined) {
      this.errorMessage = 'Por favor, rellena todos los campos obligatorios.';
      return;
    }

    const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!emailPattern.test(this.email)) {
      this.errorMessage = 'El formato del correo electrónico no es válido.';
      return;
    }

    if (this.price < 50) {
      this.errorMessage = 'El precio por canción debe ser de al menos 50 céntimos (requisito de Stripe).';
      return;
    }

    if (this.clientId && this.clientId.length !== 32) {
      this.errorMessage = 'El Client ID de Spotify debe tener exactamente 32 caracteres.';
      return;
    }

    if (this.clientSecret && this.clientSecret.length !== 32) {
        this.errorMessage = 'El Client Secret de Spotify debe tener exactamente 32 caracteres.';
        return;
      }
    
    if (this.pwd1 !== this.pwd2) {
      this.errorMessage = 'Las contraseñas no coinciden.';
      return;
    }

    // --- CAPTURAR FIRMA ---
    // Magia del Canvas: .toDataURL() convierte el dibujo en un String Base64 
    // (ej: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA...")
    // Este string es lo que guardaremos en la base de datos como 'signature'.
    const signatureImage = this.canvasRef.nativeElement.toDataURL('image/png');

    // Enviamos todo al servicio
    this.service.register(
      this.email, 
      this.pwd1, 
      this.bar, 
      this.clientId, 
      this.clientSecret, 
      this.price,
      this.address || '', 
      this.latitude, 
      this.longitude,
      signatureImage // Enviamos la firma convertida
    ).subscribe({
        next: (ok) => {
          this.registroOK = true;
          this.errorMessage = ''; 
        },
        error: (error) => {
          console.error(error);
          this.registroOK = false;
          
          if (error.status === 409 || error.error?.message?.includes('exist')) {
            this.errorMessage = 'Este correo ya está registrado. Prueba a iniciar sesión.';
          } else {
            this.errorMessage = 'Error en el registro. Revisa los datos o prueba con otro email.';
          }
        }
      });
  }
}
