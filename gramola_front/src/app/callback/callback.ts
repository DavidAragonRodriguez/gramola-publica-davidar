import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { SpotiService } from '../spoti';
import { UserService } from '../user'; 
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-callback',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './callback.html',
  styleUrls: ['./callback.css']
})
export class CallbackComponent implements OnInit {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private spotiService: SpotiService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    // Escuchamos la URL para capturar el parámetro '?code=...' que nos envía Spotify
    this.route.queryParams.subscribe(params => {
      const code = params['code'];
      
      if (code) {
        // 1. CANJEAR CÓDIGO POR TOKEN
        // Enviamos el código a nuestro backend, y este habla con Spotify para obtener el Access Token.
        this.spotiService.getAuthorizationToken(code).subscribe({
          next: (result) => {
            console.log("Token obtenido. Refrescando sesión...");

            // 2. RECUPERAR SESIÓN DE USUARIO (CRÍTICO)
            // Al volver de una web externa (Spotify), necesitamos asegurar que el navegador
            // sigue reconociendo nuestra sesión (Cookie JSESSIONID).
            // Llamamos a 'refresh()' para "despertar" la sesión y obtener los datos actualizados.
            this.userService.refresh().subscribe({
                next: (freshUser) => {
                    // 3. ÉXITO: Restauramos los datos en sessionStorage
                    sessionStorage.setItem('user', JSON.stringify(freshUser));
                    
                    if (result.access_token) {
                        sessionStorage.setItem('spotiToken', result.access_token);
                    }

                    console.log("Sesión restaurada. ¡A la música!");
                    // Finalmente, entramos a la aplicación principal
                    this.router.navigate(['/music']);
                },
                error: (e) => {
                    console.error("Error recuperando sesión", e);
                    // Si falla el refresh (la cookie se perdió o caducó), volvemos al login
                    this.router.navigate(['/login']);
                }
            });
          },
          error: (err) => {
            console.error('Error al obtener token de Spotify', err);
            this.router.navigate(['/login']);
          }
        });
      } else {
        // Si no hay código (el usuario canceló o hubo error en Spotify)
        console.error("Spotify no ha devuelto código de autorización.");
        this.router.navigate(['/login']);
      }
    });
  }
}
