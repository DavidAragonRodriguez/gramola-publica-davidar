import { Component } from '@angular/core';
import { RouterLink } from '@angular/router'; // IMPORTANTE: Para que funcionen los enlaces sin recargar

@Component({
  selector: 'app-welcome',
  standalone: true, // Componente moderno de Angular (sin NgModules)
  imports: [RouterLink], // Importamos RouterLink aquí para poder usarlo en el HTML
  templateUrl: './welcome.html',
  styleUrl: './welcome.css'
})
export class WelcomeComponent {
  // Este componente es muy sencillo, solo muestra información estática.
}
