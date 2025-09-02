import {Component, inject, OnInit} from '@angular/core';
import {LoginInfo} from '../login-info';
import {AuthService} from '../auth.service';
import {TokenStorageService} from '../token-storage.service';
import {NgIf} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  imports: [NgIf, FormsModule, RouterLink],
  standalone: true,
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  form: any = {};
  token?: string;
  isLoggedIn = false;
  isLoginFailed = false;
  errorMessage = '';
  public roles: string[] = []; // Cambiado a public para usar en template
  private loginInfo?: LoginInfo;

  private authService = inject(AuthService);
  private tokenStorage = inject(TokenStorageService);
  private router = inject(Router);

  ngOnInit() {
    // Usar el método que ya tienes en el service
    if (this.tokenStorage.isTokenValid()) {
      this.isLoggedIn = true;
      this.roles = this.tokenStorage.getAuthorities();
    } else {
      // Estado inicial limpio
      this.isLoggedIn = false;
      this.roles = [];
    }
  }

  onSubmit() {
    console.log(this.form);

    this.loginInfo = new LoginInfo(this.form.username, this.form.password);

    this.authService.attemptAuth(this.loginInfo).subscribe({
      next: (data) => {
        this.tokenStorage.saveToken(data.accessToken || '{}');
        this.tokenStorage.saveUsername(data.username || '{}');
        this.tokenStorage.saveAuthorities(data.authorities || []);

        this.isLoginFailed = false;
        this.isLoggedIn = true;
        this.token = this.tokenStorage.getToken();
        this.roles = this.tokenStorage.getAuthorities();

        // Redirigir según el rol
        if (this.roles.includes('ROLE_TEACHER')) {
          console.log('Redirect to teacher dashboard');
          this.router.navigate(['/teacher']);
        } else if (this.roles.includes('ROLE_STUDENT')) {
          console.log('Redirect to student dashboard');
          this.router.navigate(['/student']);
        }

        // No recargar página después del login exitoso
        // this.reloadPage();
      },
      error: (error) => {
        console.log(error);
        this.errorMessage = error.error?.message || 'Usuario o contraseña incorrectos';
        this.isLoginFailed = true;
      }
    });
  }

  logout() {
    this.tokenStorage.signOut();
    this.isLoggedIn = false;
    this.roles = [];
    this.router.navigate(['/login']); // Redirigir al login en lugar de recargar
  }

  reloadPage() {
    window.location.reload();
  }
}
