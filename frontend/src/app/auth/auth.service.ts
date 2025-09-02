import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders, HttpErrorResponse} from '@angular/common/http';
import {LoginInfo} from './login-info';
import {Observable, throwError} from 'rxjs';
import {JwtResponse} from './jwt-response';
import {SignupInfo} from './signup-info';
import { catchError } from 'rxjs/operators';

const httpOptions = {
  headers: new HttpHeaders({'Content-Type': 'application/json'})
};

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  // URLs del backend - ajusta según tu configuración
  private baseUrl = 'http://localhost:8080';
  private loginUrl = `${this.baseUrl}/auth/signin`;
  private signupUrl = `${this.baseUrl}/auth/signup`;

  constructor(private http: HttpClient) { }

  attemptAuth(credentials: LoginInfo): Observable<JwtResponse> {
    console.log('AuthService - Attempting login for user:', credentials.username);

    return this.http.post<JwtResponse>(this.loginUrl, credentials, httpOptions)
      .pipe(
        catchError(this.handleError)
      );
  }

  signUp(info: SignupInfo): Observable<any> {
    console.log('AuthService - Attempting signup for user:', info.username);

    return this.http.post<any>(this.signupUrl, info, httpOptions)
      .pipe(
        catchError(this.handleError)
      );
  }

  // Método para verificar si el token es válido (opcional)
  validateToken(): Observable<any> {
    const validateUrl = `${this.baseUrl}/auth/validate`;
    return this.http.get<any>(validateUrl)
      .pipe(
        catchError(this.handleError)
      );
  }

  // Método para refresh token (opcional)
  refreshToken(): Observable<JwtResponse> {
    const refreshUrl = `${this.baseUrl}/auth/refresh`;
    return this.http.post<JwtResponse>(refreshUrl, {}, httpOptions)
      .pipe(
        catchError(this.handleError)
      );
  }

  private handleError(error: HttpErrorResponse) {
    console.error('AuthService - HTTP Error:', error);

    let errorMessage = 'Error desconocido';

    if (error.error instanceof ErrorEvent) {
      // Error del lado del cliente
      errorMessage = `Error del cliente: ${error.error.message}`;
    } else {
      // Error del lado del servidor
      switch (error.status) {
        case 401:
          errorMessage = 'Invalid credentials';
          break;
        case 403:
          errorMessage = 'Access denied';
          break;
        case 404:
          errorMessage = 'Service not found';
          break;
        case 409:
          errorMessage = 'User alredady exists';
          break;
        case 500:
          errorMessage = 'Internal server error';
          break;
        default:
          errorMessage = error.error?.message || `Error ${error.status}: ${error.statusText}`;
      }
    }

    return throwError(() => ({
      status: error.status,
      message: errorMessage,
      error: error.error
    }));
  }
}
