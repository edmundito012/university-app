import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { StudentService } from '../services/student.service';
import { TokenStorageService } from '../auth/token-storage.service';

// ✅ CORREGIDO: Cambiar assignmentDate por date
interface Grade {
  id: number;
  value: number;
  subject: {
    id: number;
    name: string;
    description?: string;
  };
  date: string; // ✅ CAMBIADO: era assignmentDate
}

interface Subject {
  id: number;
  name: string;
  description?: string;
}

// ✅ CORREGIDO: Cambiar processedDate por responseDate
interface SubjectRequest {
  id: number;
  student: any;
  subject: Subject;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED';
  requestDate: string;
  responseDate?: string; // ✅ CAMBIADO: era processedDate
}

@Component({
  selector: 'app-student',
  templateUrl: './student.component.html',
  standalone: true,
  imports: [CommonModule, FormsModule],
  styleUrls: ['./student.component.css']
})
export class StudentComponent implements OnInit {
  // Datos del estudiante
  studentGrades: Grade[] = [];
  studentSubjects: Subject[] = [];
  availableSubjects: Subject[] = [];
  subjectRequests: SubjectRequest[] = [];

  // ✅ NUEVO: Para el ordenamiento alfabético
  originalSubjectsOrder: Subject[] = [];
  subjectsSortOrder: 'asc' | 'desc' | 'none' = 'none';

  // Estados de la UI
  loading: boolean = false;
  errorMessage?: string;
  successMessage?: string;

  // Pestañas activas
  activeTab: 'grades' | 'subjects' | 'requests' = 'grades';

  // Modal para solicitar asignatura
  showRequestModal: boolean = false;
  selectedSubjectId?: number;

  // Servicios inyectados
  private studentService = inject(StudentService);
  private tokenStorage = inject(TokenStorageService);
  private router = inject(Router);

  // Información del usuario
  username: string = '';

  ngOnInit() {
    // Verificar que el usuario es estudiante
    if (!this.studentService.isStudent()) {
      this.router.navigate(['/login']);
      return;
    }

    this.username = this.tokenStorage.getUsername() || '';
    this.loadStudentData();
  }

  // ✅ MEJORADO: Mejor manejo del loading
  private loadStudentData() {
    this.loading = true;
    this.clearMessages();

    let completedRequests = 0;
    const totalRequests = 3;

    const checkComplete = () => {
      completedRequests++;
      if (completedRequests >= totalRequests) {
        this.loading = false;
      }
    };

    // Cargar notas
    this.studentService.getMyGrades().subscribe({
      next: (grades: Grade[]) => {
        this.studentGrades = grades;
        console.log('Grades loaded:', grades);
      },
      error: (error) => {
        console.error('Error loading grades:', error);
      },
      complete: () => {
        checkComplete();
      }
    });

    // Cargar asignaturas
    this.studentService.getMySubjects().subscribe({
      next: (subjects: Subject[]) => {
        this.studentSubjects = subjects;
        // ✅ NUEVO: Guardar orden original
        this.originalSubjectsOrder = [...subjects];
        this.subjectsSortOrder = 'none';
        console.log('My subjects loaded:', subjects);
      },
      error: (error) => {
        console.error('Error loading subjects:', error);
      },
      complete: () => {
        checkComplete();
      }
    });

    // Cargar solicitudes
    this.studentService.getMySubjectRequests().subscribe({
      next: (requests: SubjectRequest[]) => {
        this.subjectRequests = requests;
        console.log('Subject requests loaded:', requests);
      },
      error: (error) => {
        console.error('Error loading requests:', error);
      },
      complete: () => {
        checkComplete();
      }
    });
  }

  private loadAvailableSubjects() {
    if (this.availableSubjects.length > 0) return; // Ya cargadas

    this.studentService.getAvailableSubjects().subscribe({
      next: (subjects: Subject[]) => {
        // Filtrar asignaturas en las que no está inscrito
        this.availableSubjects = subjects.filter(subject =>
          !this.studentSubjects.some(mySubject => mySubject.id === subject.id)
        );
      },
      error: (error) => {
        this.handleError('Error loading available subjects', error);
      }
    });
  }

  // ========== MÉTODOS PARA PESTAÑAS ==========

  setActiveTab(tab: 'grades' | 'subjects' | 'requests') {
    this.activeTab = tab;
    this.clearMessages();

    if (tab === 'requests') {
      this.loadAvailableSubjects();
    }
  }

  // ADD THINGS TO ORDER

  sortSubjectsAlphabetically() {
    if (this.subjectsSortOrder === 'none' || this.subjectsSortOrder === 'desc') {
      // Ordenar A-Z
      this.studentSubjects.sort((a, b) => a.name.localeCompare(b.name));
      this.subjectsSortOrder = 'asc';
    } else {
      // Ordenar Z-A
      this.studentSubjects.sort((a, b) => b.name.localeCompare(a.name));
      this.subjectsSortOrder = 'desc';
    }
  }

  resetSubjectsOrder() {
    if (this.originalSubjectsOrder.length > 0) {
      this.studentSubjects = [...this.originalSubjectsOrder];
      this.subjectsSortOrder = 'none';
    }
  }

  getSortIcon(): string {
    switch (this.subjectsSortOrder) {
      case 'asc': return '🔤';
      case 'desc': return '🔡';
      default: return '📝';
    }
  }

  getSortButtonText(): string {
    switch (this.subjectsSortOrder) {
      case 'asc': return 'Sort Z-A';
      case 'desc': return 'Reset Order';
      default: return 'Sort A-Z';
    }
  }

  // ========== MÉTODOS PARA NOTAS ==========

  getGradeForSubject(subjectId: number): Grade | undefined {
    return this.studentGrades.find(grade => grade.subject.id === subjectId);
  }

  getGradeStats() {
    return this.studentService.calculateGradeStats(this.studentGrades);
  }

  getGradeClass(value: number): string {
    if (value >= 9) return 'grade-excellent';
    if (value >= 7) return 'grade-good';
    if (value >= 5) return 'grade-average';
    return 'grade-poor';
  }

  // ========== MÉTODOS PARA SOLICITUDES ==========

  openRequestModal() {
    this.loadAvailableSubjects();
    this.showRequestModal = true;
  }

  closeRequestModal() {
    this.showRequestModal = false;
    this.selectedSubjectId = undefined;
    this.clearMessages();
  }

  requestSubject() {
    if (!this.selectedSubjectId) {
      this.errorMessage = 'Please select a subject';
      return;
    }

    this.studentService.requestSubjectEnrollment(this.selectedSubjectId).subscribe({
      next: (request: SubjectRequest) => {
        this.successMessage = 'Subject request submitted successfully!';
        this.subjectRequests.push(request);
        this.closeRequestModal();
        setTimeout(() => this.clearMessages(), 3000);
      },
      error: (error) => {
        this.handleError('Error submitting request', error);
      }
    });
  }

  getRequestStatusClass(status: string): string {
    switch (status) {
      case 'PENDING': return 'status-pending';
      case 'ACCEPTED': return 'status-accepted';
      case 'REJECTED': return 'status-rejected';
      default: return '';
    }
  }

  // ========== MÉTODOS AUXILIARES ==========

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-GB');
  }

  refreshData() {
    this.loadStudentData();
    this.showSuccessMessage('Data refreshed successfully');
  }

  private handleError(context: string, error: any) {
    console.error(`${context}:`, error);
    this.errorMessage = `${context}: ${this.getErrorMessage(error)}`;
    this.loading = false;
  }

  private getErrorMessage(error: any): string {
    if (error.message) {
      return error.message;
    }
    if (error.error?.message) {
      return error.error.message;
    }
    return 'Unknown error occurred';
  }

  private showSuccessMessage(message: string) {
    this.successMessage = message;
    setTimeout(() => this.clearMessages(), 3000);
  }

  private clearMessages() {
    this.errorMessage = undefined;
    this.successMessage = undefined;
  }

  logout() {
    this.tokenStorage.signOut();
    this.router.navigate(['/login']);
  }
}
