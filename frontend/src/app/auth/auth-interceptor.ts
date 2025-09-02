import { Injectable, inject } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TokenStorageService } from './token-storage.service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  private tokenService = inject(TokenStorageService);

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    console.log('AuthInterceptor - Intercepting request to:', req.url);

    const token = this.tokenService.getToken();

    // Solo añadir el token si existe y es válido
    if (token && token !== '' && token !== '{}') {
      console.log('AuthInterceptor - Adding token to request');

      const authReq = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
      });

      return next.handle(authReq);
    }

    console.log('AuthInterceptor - No token available, sending request without authorization');
    return next.handle(req);
  }
}
