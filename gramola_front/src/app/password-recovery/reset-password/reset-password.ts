import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { UserService } from '../../user';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css'
})
export class ResetPasswordComponent implements OnInit {
  // Datos que vienen en la URL
  email = '';
  token = '';
  
  // Datos del formulario
  pwd = '';
  confirmPwd = '';
  
  // Estados de la interfaz
  loading = false;
  success = false;
  isValidLink = false; // Para proteger la vista si alguien entra sin token
  errorMessage = '';

  constructor(
    private route: ActivatedRoute, // Vital para leer ?token=XYZ de la barra de direcciones
    private userService: UserService,
    private router: Router
  ) {}

  ngOnInit() {
    // Capturamos los parámetros de la URL (Query Params)
    this.route.queryParams.subscribe(params => {
        this.token = params['token'];
        this.email = params['email'];
        
        // Validación básica: Si no hay token o email en la URL, el enlace está roto
        if (this.token && this.email) {
            this.isValidLink = true;
        } else {
            this.isValidLink = false;
        }
    });
  }

  onSubmit() {
    // 1. Limpiamos errores previos al pulsar el botón
    this.errorMessage = '';

    // 2. VALIDACIÓN FRONTEND: Comprobamos si las contraseñas coinciden AHORA.
    // Esto ahorra una llamada al servidor si el usuario se ha equivocado escribiendo.
    if (this.pwd !== this.confirmPwd) {
        this.errorMessage = "Las contraseñas no coinciden.";
        return; 
    }

    this.loading = true;

    // 3. Enviamos la nueva contraseña y el token de seguridad al backend
    this.userService.resetPassword(this.email, this.token, this.pwd).subscribe({
        next: () => {
            this.loading = false;
            this.success = true; // Muestra el mensaje de "Contraseña cambiada con éxito"
        },
        error: (err) => {
            this.loading = false;
            console.error(err);
            // El error más común aquí es que el token haya caducado o ya se haya usado
            this.errorMessage = err.error?.message || "Error al cambiar la contraseña. El enlace puede haber caducado.";
        }
    });
  }

  // Métodos de navegación simples
  goToLogin() {
    this.router.navigate(['/login']);
  }

  goToForgot() {
    this.router.navigate(['/forgot-password']);
  }
}
