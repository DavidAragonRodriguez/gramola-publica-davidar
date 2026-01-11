import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  
  // Si hay usuario, pasa. Si no, al login.
  if (sessionStorage.getItem('user')) {
    return true;
  } else {
    router.navigate(['/login']);
    return false;
  }
};
