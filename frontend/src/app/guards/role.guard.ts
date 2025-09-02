import {inject, Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot, UrlTree} from '@angular/router';
import { Observable } from 'rxjs';
import {TokenStorageService} from "../auth/token-storage.service";

@Injectable({
  providedIn: 'root'
})
export class RoleGuard implements CanActivate {

  private tokenStorageService = inject(TokenStorageService);
  private router = inject(Router);

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot): Observable<boolean | UrlTree> | Promise<boolean | UrlTree> | boolean | UrlTree {

    console.log('RoleGuard - Checking access for route:', state.url);

    // Verificar si el usuario está autenticado
    if (!this.tokenStorageService.isLoggedIn()) {
      console.log('RoleGuard - No valid token, redirecting to login');
      return this.router.createUrlTree(['/auth/login']);
    }

    // Obtener roles del usuario y roles requeridos
    const userAuthorities = this.tokenStorageService.getAuthorities();
    const requiredRoles = route.data['roles'] || [];

    console.log('RoleGuard - User authorities:', userAuthorities);
    console.log('RoleGuard - Required roles:', requiredRoles);

    // Si no se especifican roles, solo verificar autenticación
    if (requiredRoles.length === 0) {
      console.log('RoleGuard - No specific roles required, access granted');
      return true;
    }

    // Verificar si el usuario tiene alguno de los roles requeridos
    const hasRequiredRole = this.tokenStorageService.hasAnyRole(requiredRoles);

    if (hasRequiredRole) {
      console.log('RoleGuard - Access granted');
      return true;
    }

    // Si no tiene permisos, redirigir según el caso
    console.log('RoleGuard - Access denied, insufficient permissions');

    // Redirigir a una página apropiada según los roles del usuario
    if (this.tokenStorageService.hasRole('ROLE_TEACHER')) {
      return this.router.createUrlTree(['/teacher']);
    } else if (this.tokenStorageService.hasAnyRole(['ROLE_STUDENT'])) {
      return this.router.createUrlTree(['/student']);
    }

    // Si no tiene ningún rol válido, ir al home
    return this.router.createUrlTree(['/']);
  }
}
