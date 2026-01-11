import { Routes } from '@angular/router';
import { WelcomeComponent } from './welcome/welcome';
import { Register } from './register/register';
import { PaymentComponent } from './payment/payment';
import { Login } from './login/login';
import { CallbackComponent } from './callback/callback';
import { MusicComponent } from './music/music';
import { ForgotPasswordComponent } from './password-recovery/forgot-password/forgot-password';
import { ResetPasswordComponent } from './password-recovery/reset-password/reset-password';

// --- Importamos los guardias ---
import { authGuard } from './guards/auth.guard';
import { noAuthGuard } from './guards/no-auth.guard';

export const routes: Routes = [
    // 1. ZONA PÚBLICA (Solo para NO logueados)
    { 
        path: '', 
        component: WelcomeComponent,
        canActivate: [noAuthGuard] 
    },
    { 
        path: 'login', 
        component: Login,
        canActivate: [noAuthGuard] 
    },
    { 
        path: 'register', 
        component: Register,
        canActivate: [noAuthGuard] 
    },

    // --- Rutas de recuperación de contraseña ---
    {
        path: 'forgot-password',
        component: ForgotPasswordComponent,
        canActivate: [noAuthGuard]
    },
    {
        path: 'reset-password',
        component: ResetPasswordComponent,
        canActivate: [noAuthGuard]
    },

    // 2. RUTAS DE ACCESO ESPECIAL
    { path: 'payment', component: PaymentComponent },

    // 3. ZONA PRIVADA (Solo para logueados)
    { 
        path: 'callback', 
        component: CallbackComponent
    },
    { 
        path: 'music', 
        component: MusicComponent,
        canActivate: [authGuard] 
    },

    // Redirección por defecto
    { path : '**', redirectTo: '' }
];
