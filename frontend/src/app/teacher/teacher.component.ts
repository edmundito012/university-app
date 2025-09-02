import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { TeacherService } from '../services/teacher.service';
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
  subjects?: any[];
  grades?: any[];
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
  date: string;
}

interface SubjectRequest {
  id: number;
  student: Student;
  subject: Subject;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED';
  requestDate: string;
  responseDate?: string;
}

@Component({
  selector: 'app-teacher',
  templateUrl: './teacher.component.html',
  standalone: true,
  imports: [CommonModule, FormsModule],
  styleUrls: ['./teacher.component.css']
})
export class TeacherComponent implements OnInit {
  // Datos
  students: Student[] = [];
  subjects: Subject[] = [];
  grades: Grade[] = [];
  pendingRequests: SubjectRequest[] = [];

  // Estados UI
  loading: boolean = false;
  errorMessage?: string;
  successMessage?: string;
  activeTab: 'students' | 'subjects' | 'grades' | 'requests' = 'students';

  // Modales
  showGradeModal: boolean = false;
  showSubjectModal: boolean = false;
  showStudentModal: boolean = false;
  showAddStudentModal: boolean = false;
  showEditGradeModal: boolean = false;
  showManageStudentsModal: boolean = false;

  // Formularios
  gradeForm = {
    studentId: null as number | null,
    subjectId: null as number | null,
    value: null as number | null
  };

  subjectForm = {
    name: '',
    description: ''
  };

  addStudentForm = {
    subjectId: null as number | null,
    studentId: null as number | null
  };

  editGradeForm = {
    gradeId: null as number | null,
    value: null as number | null,
    studentName: '',
    subjectName: ''
  };

  selectedStudent?: Student;
  selectedSubject?: Subject;
  selectedGrade?: Grade;

  // Servicios
  private teacherService = inject(TeacherService);
  private tokenStorage = inject(TokenStorageService);
  private router = inject(Router);

  username: string = '';

  ngOnInit() {
    if (!this.teacherService.isTeacher()) {
      this.router.navigate(['/login']);
      return;
    }

    this.username = this.tokenStorage.getUsername() || '';
    this.loadAllData();
  }

  private loadAllData() {
    this.loading = true;
    this.clearMessages();

    let completedRequests = 0;
    const totalRequests = 4;

    const checkComplete = () => {
      completedRequests++;
      if (completedRequests >= totalRequests) {
        this.loading = false;
      }
    };

    this.loadStudents(checkComplete);
    this.loadSubjects(checkComplete);
    this.loadGrades(checkComplete);
    this.loadPendingRequests(checkComplete);
  }

  private loadStudents(callback?: () => void) {
    this.teacherService.getAllStudents().subscribe({
      next: (students) => {
        this.students = students;
        console.log('Students loaded:', students);
      },
      error: (error) => {
        console.error('Error loading students:', error);
      },
      complete: () => {
        if (callback) callback();
      }
    });
  }

  private loadSubjects(callback?: () => void) {
    this.teacherService.getAllSubjects().subscribe({
      next: (subjects) => {
        this.subjects = subjects;
        console.log('Subjects loaded:', subjects);
      },
      error: (error) => {
        console.error('Error loading subjects:', error);
      },
      complete: () => {
        if (callback) callback();
      }
    });
  }

  private loadGrades(callback?: () => void) {
    this.teacherService.getAllGrades().subscribe({
      next: (grades) => {
        this.grades = grades;
        console.log('Grades loaded:', grades);
      },
      error: (error) => {
        console.error('Error loading grades:', error);
      },
      complete: () => {
        if (callback) callback();
      }
    });
  }

  private loadPendingRequests(callback?: () => void) {
    this.teacherService.getPendingRequests().subscribe({
      next: (requests) => {
        this.pendingRequests = requests;
        console.log('Pending requests loaded:', requests);
      },
      error: (error) => {
        console.error('Error loading requests:', error);
      },
      complete: () => {
        if (callback) callback();
      }
    });
  }

  // ========== MÉTODOS DE PESTAÑAS ==========

  setActiveTab(tab: 'students' | 'subjects' | 'grades' | 'requests') {
    this.activeTab = tab;
    this.clearMessages();
  }

  // ========== MÉTODOS DE ASIGNATURAS ==========

  openSubjectModal() {
    this.subjectForm = { name: '', description: '' };
    this.showSubjectModal = true;
  }

  closeSubjectModal() {
    this.showSubjectModal = false;
    this.clearMessages();
  }

  createSubject() {
    if (!this.subjectForm.name.trim()) {
      this.errorMessage = 'Subject name is required';
      return;
    }

    this.teacherService.createSubject(this.subjectForm).subscribe({
      next: (subject) => {
        this.subjects.push(subject);
        this.showSuccessMessage('Subject created successfully!');
        this.closeSubjectModal();
      },
      error: (error) => this.handleError('Error creating subject', error)
    });
  }

  // ========== MÉTODOS PARA AÑADIR ESTUDIANTE ==========

  openAddStudentModal(subject: Subject) {
    this.selectedSubject = subject;
    this.addStudentForm = {
      subjectId: subject.id,
      studentId: null
    };
    this.showAddStudentModal = true;
  }

  closeAddStudentModal() {
    this.showAddStudentModal = false;
    this.selectedSubject = undefined;
    this.addStudentForm = {
      subjectId: null,
      studentId: null
    };
    this.clearMessages();
  }

  getAvailableStudentsForSubject(): Student[] {
    if (!this.selectedSubject) return [];

    return this.students.filter(student => {
      const enrolledStudentIds = this.selectedSubject?.students?.map(s => s.id) || [];
      return !enrolledStudentIds.includes(student.id);
    });
  }

  addStudentToSubject() {
    const { studentId, subjectId } = this.addStudentForm;

    if (!studentId || !subjectId) {
      this.errorMessage = 'Please select a student';
      return;
    }

    this.teacherService.addStudentToSubject(studentId, subjectId).subscribe({
      next: () => {
        this.showSuccessMessage('Student added to subject successfully!');
        this.closeAddStudentModal();
        this.loadStudents();
        this.loadSubjects();
      },
      error: (error) => this.handleError('Error adding student to subject', error)
    });
  }

  // ========== MÉTODOS PARA GESTIONAR ESTUDIANTES ==========

  openManageStudentsModal(subject: Subject) {
    this.selectedSubject = subject;
    this.showManageStudentsModal = true;
  }

  closeManageStudentsModal() {
    this.showManageStudentsModal = false;
    this.selectedSubject = undefined;
    this.clearMessages();
  }

  getEnrolledStudentsForSubject(): Student[] {
    if (!this.selectedSubject) return [];

    return this.students.filter(student => {
      return student.subjects?.some(s => s.id === this.selectedSubject?.id) || false;
    });
  }

  openAddStudentModalFromManage() {
    this.closeManageStudentsModal();
    if (this.selectedSubject) {
      this.openAddStudentModal(this.selectedSubject);
    }
  }

  removeStudentFromSubject(student: Student, subject: Subject) {
    const confirmMessage = `Are you sure you want to remove ${this.getStudentName(student)} from ${subject.name}? This will also delete all their grades in this subject.`;

    if (confirm(confirmMessage)) {
      this.teacherService.removeStudentFromSubject(student.id, subject.id).subscribe({
        next: () => {
          this.showSuccessMessage('Student removed from subject successfully!');
          this.loadStudents();
          this.loadSubjects();
          this.loadGrades();
        },
        error: (error) => this.handleError('Error removing student from subject', error)
      });
    }
  }

  // ========== MÉTODOS PARA ELIMINAR ESTUDIANTE ==========

  deleteStudent(student: Student) {
    const confirmMessage = `Are you sure you want to permanently delete ${this.getStudentName(student)}? This action cannot be undone and will remove all their data including grades.`;

    if (confirm(confirmMessage)) {
      this.teacherService.deleteStudent(student.id).subscribe({
        next: () => {
          this.showSuccessMessage('Student deleted successfully!');
          this.loadAllData();
        },
        error: (error) => this.handleError('Error deleting student', error)
      });
    }
  }

  // ========== MÉTODOS DE NOTAS (CREAR) ==========

  openGradeModal(student?: Student, subject?: Subject) {
    this.gradeForm = {
      studentId: student?.id || null,
      subjectId: subject?.id || null,
      value: null
    };
    this.showGradeModal = true;
  }

  closeGradeModal() {
    this.showGradeModal = false;
    this.clearMessages();
  }

  assignGrade() {
    const { studentId, subjectId, value } = this.gradeForm;

    if (!studentId || !subjectId || !value) {
      this.errorMessage = 'All fields are required';
      return;
    }

    if (value < 0 || value > 10) {
      this.errorMessage = 'Grade must be between 0 and 10';
      return;
    }

    this.teacherService.assignGrade(studentId, subjectId, value).subscribe({
      next: (grade) => {
        this.loadGrades();
        this.showSuccessMessage('Grade assigned successfully!');
        this.closeGradeModal();
      },
      error: (error) => this.handleError('Error assigning grade', error)
    });
  }

  // ========== MÉTODOS PARA EDITAR NOTAS ==========

  openEditGradeModal(grade: Grade) {
    this.selectedGrade = grade;
    this.editGradeForm = {
      gradeId: grade.id,
      value: grade.value,
      studentName: this.getStudentName(grade.student),
      subjectName: grade.subject.name
    };
    this.showEditGradeModal = true;
  }

  closeEditGradeModal() {
    this.showEditGradeModal = false;
    this.selectedGrade = undefined;
    this.editGradeForm = {
      gradeId: null,
      value: null,
      studentName: '',
      subjectName: ''
    };
    this.clearMessages();
  }

  updateGrade() {
    const { gradeId, value } = this.editGradeForm;

    if (!gradeId || value === null || value === undefined) {
      this.errorMessage = 'Grade value is required';
      return;
    }

    if (value < 0 || value > 10) {
      this.errorMessage = 'Grade must be between 0 and 10';
      return;
    }

    this.teacherService.updateGrade(gradeId, value).subscribe({
      next: () => {
        const gradeIndex = this.grades.findIndex(g => g.id === gradeId);
        if (gradeIndex > -1) {
          this.grades[gradeIndex].value = value;
        }

        this.showSuccessMessage('Grade updated successfully!');
        this.closeEditGradeModal();
      },
      error: (error) => this.handleError('Error updating grade', error)
    });
  }

  // ========== MÉTODOS DE SOLICITUDES ==========

  acceptRequest(request: SubjectRequest) {
    this.teacherService.acceptRequest(request.id).subscribe({
      next: (updatedRequest) => {
        const index = this.pendingRequests.findIndex(r => r.id === request.id);
        if (index > -1) {
          this.pendingRequests.splice(index, 1);
        }
        this.showSuccessMessage('Request accepted successfully!');
        this.loadStudents();
        this.loadSubjects();
      },
      error: (error) => this.handleError('Error accepting request', error)
    });
  }

  rejectRequest(request: SubjectRequest) {
    this.teacherService.rejectRequest(request.id).subscribe({
      next: (updatedRequest) => {
        const index = this.pendingRequests.findIndex(r => r.id === request.id);
        if (index > -1) {
          this.pendingRequests.splice(index, 1);
        }
        this.showSuccessMessage('Request rejected');
      },
      error: (error) => this.handleError('Error rejecting request', error)
    });
  }

  // ========== MÉTODOS DE ESTUDIANTES ==========

  viewStudentDetails(student: Student) {
    this.selectedStudent = student;
    this.showStudentModal = true;
  }

  closeStudentModal() {
    this.showStudentModal = false;
    this.selectedStudent = undefined;
  }

  // ========== MÉTODOS AUXILIARES ==========

  getStudentName(student: Student): string {
    if (!student || !student.user) {
      return 'Unknown Student';
    }

    const user = student.user;
    if (user.firstname && user.lastname) {
      return `${user.firstname} ${user.lastname}`;
    }
    return user.username || 'Unknown';
  }

  getGradeClass(value: number): string {
    if (value >= 9) return 'grade-excellent';
    if (value >= 7) return 'grade-good';
    if (value >= 5) return 'grade-average';
    return 'grade-poor';
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-GB');
  }

  refreshData() {
    this.loadAllData();
    this.showSuccessMessage('Data refreshed successfully');
  }

  private handleError(context: string, error: any) {
    console.error(`${context}:`, error);
    this.errorMessage = `${context}: ${this.getErrorMessage(error)}`;
    this.loading = false;
  }

  private getErrorMessage(error: any): string {
    if (error.message) return error.message;
    if (error.error?.message) return error.error.message;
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
