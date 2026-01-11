import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserService } from '../user';
import { environment } from '../../environments/environment';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink], 
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  email = '';
  pwd = '';
  mostrarPassword = false;
  errorMessage = '';

  constructor(private userService: UserService, private router: Router) {}

  togglePassword() { this.mostrarPassword = !this.mostrarPassword; }

  onSubmit() {
    this.errorMessage = '';
    // Validación básica: Si faltan datos, no molestamos al servidor
    if (!this.email || !this.pwd) return;

    // Validación de formato de email (Regex)
    const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!emailPattern.test(this.email)) {
      this.errorMessage = 'El formato del correo electrónico no es válido.';
      return; 
    }

    // 1. PRIMER LOGIN: Contra nuestra propia base de datos (Spring Boot)
    this.userService.login(this.email, this.pwd).subscribe({
      next: (user) => {
        // Si el login es correcto, guardamos el usuario en sessionStorage
        // para tener sus datos a mano (nombre, email, etc.)
        sessionStorage.setItem('user', JSON.stringify(user));
        
        const myClientId = user.clientId; 
        
        // Validación de seguridad: El Client ID debe tener la longitud correcta
        if (!myClientId || myClientId.length !== 32) {
            this.errorMessage = 'El Client ID registrado no es válido.';
            return; 
        }

        // Guardamos el Client ID para usarlo luego si hace falta
        sessionStorage.setItem('clientId', myClientId); 

        // 2. SEGUNDO LOGIN (OAUTH): Redirección a Spotify
        // Necesitamos que el usuario nos de permiso para usar su cuenta de Spotify.
        
        // Permisos (Scopes) que vamos a pedir:
        const scopes = 'user-read-private user-read-email playlist-read-private user-modify-playback-state user-read-playback-state';
        
        // URL de retorno: A dónde nos mandará Spotify después de aceptar
        const redirectUri = environment.redirectUri;
        
        // Construimos la URL de autorización oficial de Spotify
        const spotifyUrl = `${environment.spotifyAuthUrl}${myClientId}&response_type=code&redirect_uri=${encodeURIComponent(redirectUri)}&scope=${encodeURIComponent(scopes)}&show_dialog=true`;

        // Redirigimos al navegador fuera de nuestra app, hacia la web de Spotify
        window.location.href = spotifyUrl;
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = err.error?.message || 'Credenciales incorrectas.';
      }
    });
  }
}
