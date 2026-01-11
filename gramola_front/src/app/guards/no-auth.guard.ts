import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const noAuthGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  
  // Si YA hay usuario, NO deberías estar aquí -> Vete a music
  if (sessionStorage.getItem('user')) {
    router.navigate(['/music']);
    return false;
  }
  
  // Si NO hay usuario, puedes ver el login/registro
  return true;
};
