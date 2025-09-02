import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { TokenStorageService } from '../auth/token-storage.service';

interface Grade {
  id: number;
  value: number;
  subject: {
    id: number;
    name: string;
    description?: string;
  };
  date: string;
}

interface Subject {
  id: number;
  name: string;
  description?: string;
}

interface Student {
  id: number;
  user: {
    id: number;
    username: string;
    firstname?: string;
    lastname?: string;
    email?: string;
    telephone?: string;
  };
  subjects: Subject[];
  grades: Grade[];
}

interface SubjectRequest {
  id: number;
  student: Student;
  subject: Subject;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED';
  requestDate: string;
  processedDate?: string;
}

@Injectable({
  providedIn: 'root'
})
export class StudentService {
  private baseUrl = 'http://localhost:8080'; // Sin /api como en tu backend
  private http = inject(HttpClient);
  private tokenStorage = inject(TokenStorageService);

  // Headers con token JWT
  private getHttpOptions() {
    const token = this.tokenStorage.getToken();
    return {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      })
    };
  }

  // ========== MÉTODOS PARA ESTUDIANTES ==========

  /**
   * Obtener las notas del estudiante autenticado
   * Endpoint: GET /api/grades/student/me
   */
  getMyGrades(): Observable<Grade[]> {
    return this.http.get<Grade[]>(`${this.baseUrl}/grades/student/me`, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Obtener nota específica de una asignatura
   * Endpoint: GET /api/grades/subject/{subjectId}/me
   */
  getMyGradeBySubject(subjectId: number): Observable<Grade> {
    return this.http.get<Grade>(`${this.baseUrl}/grades/subject/${subjectId}/me`, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Obtener las asignaturas del estudiante (en las que está inscrito)
   * Endpoint: GET /api/subjects/me
   */
  getMySubjects(): Observable<Subject[]> {
    return this.http.get<Subject[]>(`${this.baseUrl}/subjects/me`, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Obtener todas las asignaturas disponibles (para solicitar inscripción)
   * Endpoint: GET /api/subjects/available
   */
  getAvailableSubjects(): Observable<Subject[]> {
    return this.http.get<Subject[]>(`${this.baseUrl}/subjects/available`, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Solicitar inscripción en una asignatura
   * Endpoint: POST /api/subject-requests/request/{subjectId}
   */
  requestSubjectEnrollment(subjectId: number): Observable<SubjectRequest> {
    return this.http.post<SubjectRequest>(
      `${this.baseUrl}/subject-requests/request/${subjectId}`,
      {},
      this.getHttpOptions()
    ).pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Obtener solicitudes de inscripción del estudiante
   * Endpoint: GET /api/subject-requests/my-requests
   */
  getMySubjectRequests(): Observable<SubjectRequest[]> {
    return this.http.get<SubjectRequest[]>(`${this.baseUrl}/subject-requests/my-requests`, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  // ========== MÉTODOS AUXILIARES ==========

  /**
   * Manejar errores HTTP
   */
  private handleError(error: any) {
    console.error('StudentService Error:', error);

    let errorMessage = 'An error occurred';
    if (error.error?.message) {
      errorMessage = error.error.message;
    } else if (error.message) {
      errorMessage = error.message;
    } else if (error.status === 401) {
      errorMessage = 'Unauthorized - Please login again';
    } else if (error.status === 403) {
      errorMessage = 'Access denied - Insufficient permissions';
    } else if (error.status === 404) {
      errorMessage = 'Resource not found';
    }

    return throwError(() => ({
      status: error.status || 500,
      message: errorMessage,
      error: error.error
    }));
  }

  /**
   * Verificar si el usuario actual es estudiante
   */
  isStudent(): boolean {
    return this.tokenStorage.hasRole('ROLE_STUDENT');
  }

  /**
   * Obtener información del perfil del estudiante autenticado
   * Endpoint: GET /api/students/me (necesitas crear este endpoint en el backend)
   */
  getMyProfile(): Observable<Student> {
    return this.http.get<Student>(`${this.baseUrl}/students/me`, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Actualizar información personal del estudiante
   * Endpoint: PATCH /api/students/me
   */
  updateMyProfile(profileData: any): Observable<Student> {
    return this.http.patch<Student>(`${this.baseUrl}/students/me`, profileData, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Cancelar solicitud de inscripción (si está pendiente)
   * Endpoint: DELETE /api/subject-requests/{requestId}
   */
  cancelSubjectRequest(requestId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/subject-requests/${requestId}`, this.getHttpOptions())
      .pipe(
        catchError(this.handleError)
      );
  }

  /**
   * Obtener todas las asignaturas disponibles con filtros
   */
  getAvailableSubjectsFiltered(enrolledSubjectIds: number[]): Observable<Subject[]> {
    return this.getAvailableSubjects().pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Verificar si ya tiene una solicitud pendiente para una asignatura
   */
  hasPendingRequestForSubject(subjectId: number, requests: SubjectRequest[]): boolean {
    return requests.some(request =>
      request.subject.id === subjectId && request.status === 'PENDING'
    );
  }

  /**
   * Filtrar asignaturas disponibles excluyendo las ya inscritas y las con solicitudes pendientes
   */
  filterAvailableSubjects(allSubjects: Subject[], enrolledSubjects: Subject[], requests: SubjectRequest[]): Subject[] {
    const enrolledIds = enrolledSubjects.map(s => s.id);
    const pendingRequestIds = requests
      .filter(r => r.status === 'PENDING')
      .map(r => r.subject.id);

    return allSubjects.filter(subject =>
      !enrolledIds.includes(subject.id) &&
      !pendingRequestIds.includes(subject.id)
    );
  }

  /**
   * Calcular estadísticas de notas
   */
  calculateGradeStats(grades: Grade[]) {
    if (!grades || grades.length === 0) {
      return {
        average: 0,
        highest: 0,
        lowest: 0,
        total: 0,
        passed: 0,
        failed: 0
      };
    }

    const values = grades.map(g => g.value);
    const average = values.reduce((sum, val) => sum + val, 0) / values.length;
    const highest = Math.max(...values);
    const lowest = Math.min(...values);
    const passed = values.filter(val => val >= 5).length;
    const failed = values.filter(val => val < 5).length;

    return {
      average: Math.round(average * 100) / 100,
      highest,
      lowest,
      total: grades.length,
      passed,
      failed
    };
  }

  /**
   * Obtener el progreso académico del estudiante
   */
  getAcademicProgress(grades: Grade[], subjects: Subject[]) {
    const stats = this.calculateGradeStats(grades);
    const completionRate = subjects.length > 0 ? (grades.length / subjects.length) * 100 : 0;

    return {
      ...stats,
      totalSubjects: subjects.length,
      gradedSubjects: grades.length,
      ungradedSubjects: subjects.length - grades.length,
      completionRate: Math.round(completionRate)
    };
  }

  /**
   * El token se valida automáticamente en:
   * 1. RoleGuard (antes de acceder al componente)
   * 2. HTTP Interceptor (en cada petición)
   * 3. Backend Spring Security (en cada endpoint)
   *
   * No necesitas validaciones adicionales aquí.
   */
}
