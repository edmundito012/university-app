import {Component, inject, OnInit} from '@angular/core';
import {AuthService} from '../auth.service';
import {SignupInfo} from '../signup-info';
import {NgIf} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  imports: [NgIf, FormsModule, RouterLink],
  standalone: true,
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {
  form: any = {
    username: '',
    password: '',
    firstname: '',
    lastname: '',
    email: '',
    telephone: '',
    roleType: 'student' // valor por defecto coincide con el HTML
  };

  signupInfo?: SignupInfo;
  isSignedUp = false;
  isSignUpFailed = false;
  errorMessage = '';

  private authService = inject(AuthService);
  private router = inject(Router);

  ngOnInit() { }

  onSubmit() {
    console.log('Form data:', this.form);

    // Preparar el objeto de roles
    const roles = [this.form.roleType]; // ['student'] o ['teacher']

    this.signupInfo = new SignupInfo(
      this.form.username,
      this.form.password,
      this.form.firstname,
      this.form.lastname,
      this.form.email,
      this.form.telephone,
      roles
    );

    this.authService.signUp(this.signupInfo).subscribe({
      next: (data) => {
        console.log('Registration successful:', data);
        this.isSignedUp = true;
        this.isSignUpFailed = false;
        // Opcional: redirigir automáticamente al login después de 3 segundos
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 3000);
      },
      error: (error) => {
        console.log('Registration error:', error);
        this.errorMessage = error.error?.message || 'Error en el registro';
        this.isSignUpFailed = true;
      }
    });
  }
}
