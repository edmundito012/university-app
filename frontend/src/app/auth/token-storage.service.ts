import { Injectable } from '@angular/core';

const TOKEN_KEY = 'AuthToken';
const USERNAME_KEY = 'AuthUsername';
const AUTHORITIES_KEY = 'AuthAuthorities';

@Injectable({
  providedIn: 'root'
})
export class TokenStorageService {
  private roles: Array<string> = [];

  constructor() { }

  signOut() {
    window.sessionStorage.clear();
    this.roles = [];
  }

  public saveToken(token: string) {
    window.sessionStorage.removeItem(TOKEN_KEY);
    window.sessionStorage.setItem(TOKEN_KEY, token);
  }

  public getToken(): string {
    const token = sessionStorage.getItem(TOKEN_KEY);
    return token && token !== 'null' && token !== '{}' ? token : '';
  }

  public isTokenValid(): boolean {
    const token = this.getToken();
    return token !== '' && token !== '{}' && token !== null;
  }

  public saveUsername(username: string) {
    window.sessionStorage.removeItem(USERNAME_KEY);
    window.sessionStorage.setItem(USERNAME_KEY, username);
  }

  public getUsername(): string {
    const username = sessionStorage.getItem(USERNAME_KEY);
    return username && username !== 'null' && username !== '{}' ? username : '';
  }

  public saveAuthorities(authorities: string[]) {
    window.sessionStorage.removeItem(AUTHORITIES_KEY);
    window.sessionStorage.setItem(AUTHORITIES_KEY, JSON.stringify(authorities));
  }

  public getAuthorities(): string[] {
    this.roles = [];

    try {
      const token = this.getToken();
      if (token && token !== '' && token !== '{}') {
        const authoritiesData = sessionStorage.getItem(AUTHORITIES_KEY);

        if (authoritiesData && authoritiesData !== 'null' && authoritiesData !== '{}') {
          const parsedAuthorities = JSON.parse(authoritiesData);

          // Manejar diferentes formatos de authorities del backend
          if (Array.isArray(parsedAuthorities)) {
            parsedAuthorities.forEach((authority: any) => {
              if (typeof authority === 'string') {
                // Si es un string directo
                this.roles.push(authority);
              } else if (authority && authority.authority) {
                // Si es un objeto con propiedad authority
                this.roles.push(authority.authority);
              } else if (authority && authority.role) {
                // Si es un objeto con propiedad role
                this.roles.push(authority.role);
              }
            });
          }
        }
      }
    } catch (error) {
      console.error('Error parsing authorities:', error);
      this.roles = [];
    }

    return this.roles;
  }

  public hasRole(role: string): boolean {
    const authorities = this.getAuthorities();
    return authorities.includes(role);
  }

  public hasAnyRole(roles: string[]): boolean {
    const authorities = this.getAuthorities();
    return roles.some(role => authorities.includes(role));
  }

  public isLoggedIn(): boolean {
    return this.isTokenValid() && this.getAuthorities().length > 0;
  }
}
