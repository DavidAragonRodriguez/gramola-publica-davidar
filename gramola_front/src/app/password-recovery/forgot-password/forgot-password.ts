import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserService } from '../../user';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css'
})
export class ForgotPasswordComponent {
  email = '';
  
  // Variables de estado para la UI
  loading = false;      // Para mostrar un spinner mientras se envía el correo
  emailSent = false;    // Para ocultar el formulario y mostrar "Email enviado"
  errorMessage = '';

  constructor(private userService: UserService) {}

  onSubmit() {
    this.loading = true;
    this.errorMessage = '';
    
    // Llamamos al servicio que contacta con el backend (que a su vez usa Mailtrap)
    this.userService.requestPasswordRecovery(this.email).subscribe({
      next: () => {
        this.loading = false;
        this.emailSent = true; // ¡Éxito! Cambiamos la vista.
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
        
        // Manejo inteligente de errores:
        // Si el backend devuelve 404, es que ese email no está en nuestra BBDD.
        if (err.status === 404) {
            this.errorMessage = "No existe ninguna cuenta registrada con este correo.";
        } else {
            this.errorMessage = "Error al solicitar recuperación. Vuelva a intentarlo.";
        }
      }
    });
  }
}
