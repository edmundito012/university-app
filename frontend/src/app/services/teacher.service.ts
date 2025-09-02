import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { TokenStorageService } from '../auth/token-storage.service';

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
  subjects?: Subject[];
  grades?: Grade[];
}

interface Subject {
  id: number;
  name: string;
  description?: string;
  students?: Student[];
  studentCount?: number;
}

interface Grade {
  id: number;
  value: number;
  student: Student;
  subject: Subject;
  teacher: any;
  date: string;
}

interface SubjectRequest {
  id: number;
  student: Student;
  subject: Subject;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED';
  requestDate: string;
  responseDate?: string;
  teacher?: any;
}

@Injectable({
  providedIn: 'root'
})
export class TeacherService {
  private baseUrl = 'http://localhost:8080';
  private http = inject(HttpClient);
  private tokenStorage = inject(TokenStorageService);

  private getHttpOptions() {
    const token = this.tokenStorage.getToken();
    return {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      })
    };
  }

  // ========== GESTIÓN DE ESTUDIANTES ==========

  getAllStudents(): Observable<Student[]> {
    return this.http.get<Student[]>(`${this.baseUrl}/students`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  getStudentById(id: number): Observable<Student> {
    return this.http.get<Student>(`${this.baseUrl}/students/${id}`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  updateStudent(id: number, updates: any): Observable<Student> {
    return this.http.patch<Student>(`${this.baseUrl}/students/${id}`, updates, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  deleteStudent(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/students/${id}`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  // ========== GESTIÓN DE ASIGNATURAS ==========

  getAllSubjects(): Observable<Subject[]> {
    return this.http.get<Subject[]>(`${this.baseUrl}/subjects/detailed`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  createSubject(subject: Partial<Subject>): Observable<Subject> {
    return this.http.post<Subject>(`${this.baseUrl}/subjects`, subject, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  getSubjectById(id: number): Observable<Subject> {
    return this.http.get<Subject>(`${this.baseUrl}/subjects/${id}`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  getStudentsBySubject(subjectId: number): Observable<Student[]> {
    return this.http.get<Student[]>(`${this.baseUrl}/subjects/${subjectId}/students`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  getSubjectsByStudent(studentId: number): Observable<Subject[]> {
    return this.http.get<Subject[]>(`${this.baseUrl}/subjects/student/${studentId}`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  // ========== GESTIÓN DE NOTAS ==========

  getAllGrades(): Observable<Grade[]> {
    return this.http.get<Grade[]>(`${this.baseUrl}/grades/detailed`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  getGradesByStudent(studentId: number): Observable<Grade[]> {
    return this.http.get<Grade[]>(`${this.baseUrl}/grades/student/${studentId}`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  assignGrade(studentId: number, subjectId: number, value: number): Observable<Grade> {
    const url = `${this.baseUrl}/grades?studentId=${studentId}&subjectId=${subjectId}&value=${value}`;
    return this.http.post<Grade>(url, {}, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  updateGrade(gradeId: number, newValue: number): Observable<any> {
    const url = `${this.baseUrl}/grades/${gradeId}?value=${newValue}`;
    return this.http.put<any>(url, {}, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  getGradeById(gradeId: number): Observable<Grade> {
    return this.http.get<Grade>(`${this.baseUrl}/grades/${gradeId}`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  // ========== GESTIÓN DE SOLICITUDES ==========

  getPendingRequests(): Observable<SubjectRequest[]> {
    return this.http.get<SubjectRequest[]>(`${this.baseUrl}/subject-requests/pending`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  getRequestsBySubject(subjectId: number): Observable<SubjectRequest[]> {
    return this.http.get<SubjectRequest[]>(`${this.baseUrl}/subject-requests/subject/${subjectId}`, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  acceptRequest(requestId: number): Observable<SubjectRequest> {
    return this.http.put<SubjectRequest>(`${this.baseUrl}/subject-requests/${requestId}/accept`,
      {}, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  rejectRequest(requestId: number): Observable<SubjectRequest> {
    return this.http.put<SubjectRequest>(`${this.baseUrl}/subject-requests/${requestId}/reject`,
      {}, this.getHttpOptions())
      .pipe(catchError(this.handleError));
  }

  addStudentToSubject(studentId: number, subjectId: number): Observable<any> {
    const token = this.tokenStorage.getToken();
    const headers = new HttpHeaders()
      .set('Authorization', `Bearer ${token}`)
      .set('Accept', 'application/json');

    const url = `${this.baseUrl}/subject-requests/add-student?studentId=${studentId}&subjectId=${subjectId}`;
    return this.http.post(url, {}, { headers })
      .pipe(catchError(this.handleError));
  }

  removeStudentFromSubject(studentId: number, subjectId: number): Observable<any> {
    const token = this.tokenStorage.getToken();
    const headers = new HttpHeaders()
      .set('Authorization', `Bearer ${token}`)
      .set('Accept', 'application/json');

    const url = `${this.baseUrl}/subject-requests/remove-student?studentId=${studentId}&subjectId=${subjectId}`;
    return this.http.delete(url, { headers })
      .pipe(catchError(this.handleError));
  }

  // ========== MÉTODOS AUXILIARES ==========

  isTeacher(): boolean {
    return this.tokenStorage.hasRole('ROLE_TEACHER');
  }

  private handleError(error: any) {
    console.error('TeacherService Error:', error);

    let errorMessage = 'An error occurred';
    if (error.error?.message) {
      errorMessage = error.error.message;
    } else if (error.message) {
      errorMessage = error.message;
    } else if (error.status === 401) {
      errorMessage = 'Unauthorized - Please login again';
    } else if (error.status === 403) {
      errorMessage = 'Access denied - Insufficient permissions';
    }

    return throwError(() => ({
      status: error.status || 500,
      message: errorMessage,
      error: error.error
    }));
  }
}
