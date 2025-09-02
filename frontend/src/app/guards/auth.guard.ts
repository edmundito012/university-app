import {CanActivateFn, Router} from '@angular/router';
import {TokenStorageService} from "../auth/token-storage.service";
import {inject} from "@angular/core";

export const authGuard: CanActivateFn = (route, state) => {
  const tokenStorageService = inject(TokenStorageService);
  const router = inject(Router);

  console.log('AuthGuard - Checking access for:', state.url);

  // Verificar si el usuario está autenticado
  if (!tokenStorageService.isLoggedIn()) {
    console.log('AuthGuard - No valid token, redirecting to login');
    return router.parseUrl('/auth/login');
  }

  // Obtener roles del usuario y roles requeridos
  const userAuthorities = tokenStorageService.getAuthorities();
  const requiredRoles = route.data['roles'] || [];

  console.log('AuthGuard - User authorities:', userAuthorities);
  console.log('AuthGuard - Required roles:', requiredRoles);

  // Si no se especifican roles, solo verificar autenticación
  if (requiredRoles.length === 0) {
    console.log('AuthGuard - No specific roles required, access granted');
    return true;
  }

  // Verificar si el usuario tiene alguno de los roles requeridos
  const hasRequiredRole = tokenStorageService.hasAnyRole(requiredRoles);

  if (hasRequiredRole) {
    console.log('AuthGuard - Access granted');
    return true;
  }

  // Si no tiene permisos, redirigir según el rol del usuario
  console.log('AuthGuard - Access denied, redirecting to appropriate dashboard');

  if (tokenStorageService.hasRole('ROLE_TEACHER')) {
    return router.parseUrl('/dashboard/teacher');
  } else if (tokenStorageService.hasRole('ROLE_STUDENT')) {
    return router.parseUrl('/dashboard/student');
  }

  // Si no tiene ningún rol válido, ir al login
  return router.parseUrl('/auth/login');
}
