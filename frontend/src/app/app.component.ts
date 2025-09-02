import {Component, inject, OnInit} from '@angular/core';
import {Router, RouterLink, RouterOutlet} from '@angular/router';
import {TokenStorageService} from './auth/token-storage.service';
import {NgIf} from '@angular/common';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, NgIf],
  templateUrl: './app.component.html',
  standalone: true,
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  title = 'angular19-iwa2025';
  private roles: string[] = [];
  authority?: string;
  isLoggedIn = false;
  username?: string;

  private tokenStorage = inject(TokenStorageService);
  public router = inject(Router); // Cambié a public para usar en template

  ngOnInit() {
    console.log("App init");
    this.checkAuthStatus();
  }

  private checkAuthStatus() {
    const token = this.tokenStorage.getToken();

    if (token && token !== '{}' && token !== '') {
      console.log('Token found:', token);
      this.isLoggedIn = true;
      this.roles = this.tokenStorage.getAuthorities();
      this.username = this.tokenStorage.getUsername();

      // Determinar la autoridad basada en los roles
      this.setAuthorityFromRoles();

      // Redirección automática según el rol si está en la página principal
      this.redirectUserToAppropriateRoute();
    } else {
      console.log('No valid token found');
      this.isLoggedIn = false;
      this.authority = undefined;
      this.roles = [];
      this.username = undefined;
    }
  }

  private setAuthorityFromRoles() {
    if (this.roles.includes('ROLE_ADMIN')) {
      this.authority = 'admin';
    } else if (this.roles.includes('ROLE_TEACHER')) {
      this.authority = 'teacher';
    } else if (this.roles.includes('ROLE_USER') || this.roles.includes('ROLE_STUDENT')) {
      this.authority = 'user';
    } else {
      this.authority = undefined;
    }

    console.log('Authority set to:', this.authority);
    console.log('User roles:', this.roles);
  }

  private redirectUserToAppropriateRoute() {
    // Solo redirigir si está en la raíz del sitio
    if (this.router.url === '/' || this.router.url === '') {
      if (this.roles.includes('ROLE_TEACHER')) {
        this.router.navigate(['/teacher']);
      } else if (this.roles.includes('ROLE_STUDENT')) {
        this.router.navigate(['/student']);
      }
    }
  }

  logout() {
    this.tokenStorage.signOut();
    this.isLoggedIn = false;
    this.authority = undefined;
    this.roles = [];
    this.username = undefined;
    this.router.navigate(['/login']);
  }
}
