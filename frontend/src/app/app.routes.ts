import { Routes } from '@angular/router';
import {StudentComponent} from './student/student.component';
import {TeacherComponent} from './teacher/teacher.component';
import {LoginComponent} from './auth/login/login.component';
import {RegisterComponent} from './auth/register/register.component';
import {RoleGuard} from './guards/role.guard';
import {authGuard} from './guards/auth.guard';

export const routes: Routes = [

  // Rutas de autenticación
  { path: 'login', component: LoginComponent },
  { path: 'auth/login', redirectTo: 'login', pathMatch: 'full' },
  { path: 'signup', component: RegisterComponent },
  { path: 'register', redirectTo: 'signup', pathMatch: 'full' },

  // Rutas protegidas por roles
  {
    path: 'student',
    component: StudentComponent,
    canActivate: [RoleGuard],
    data: { roles: ['ROLE_STUDENT'] }
  },
  {
    path: 'teacher',
    component: TeacherComponent,
    canActivate: [RoleGuard], // Cambié authGuard por RoleGuard para consistencia
    data: { roles: ['ROLE_TEACHER'] }
  },

  // Ruta por defecto
  { path: '', pathMatch: 'full', component: LoginComponent }, // Redirige a login si no está autenticado
  { path: 'home', redirectTo: '', pathMatch: 'full' },

  // Ruta wildcard para páginas no encontradas
  { path: '**', redirectTo: '/login' }
];
