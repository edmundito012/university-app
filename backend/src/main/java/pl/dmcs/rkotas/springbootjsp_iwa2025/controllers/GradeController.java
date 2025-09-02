package pl.dmcs.rkotas.springbootjsp_iwa2025.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Grade;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.User;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.StudentRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.SubjectRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.UserRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.security.services.GradeService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/grades")
@CrossOrigin(origins = "http://localhost:4200")
public class GradeController {

    @Autowired
    private GradeService gradeService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    // ========== ENDPOINTS PARA ESTUDIANTES ==========

    /**
     * Estudiante: Ve solo sus propias notas
     */
    @GetMapping("/student/me")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Grade> getMyGrades(Authentication authentication) {
        String username = authentication.getName();
        Student student = studentRepository.findByUser_Username(username)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return gradeService.getGradesByStudent(student);
    }

    /**
     * Estudiante: Ve su nota de una asignatura específica
     */
    @GetMapping("/subject/{subjectId}/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Grade> getMyGradeBySubject(@PathVariable Long subjectId, Authentication authentication) {
        String username = authentication.getName();
        Grade grade = gradeService.getGradeByStudentAndSubject(username, subjectId);

        if (grade == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(grade);
    }

    // ========== ENDPOINTS PARA PROFESORES ==========

    /**
     * Profesor: Ve las notas de cualquier estudiante por ID
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<Grade>> getGradesByStudent(@PathVariable Long studentId) {
        try {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            List<Grade> grades = gradeService.getGradesByStudent(student);
            return ResponseEntity.ok(grades);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener estudiantes inscritos en una asignatura (implementación simplificada)
     */
    @GetMapping("/subject/{subjectId}/enrolled-students")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<Student>> getEnrolledStudents(@PathVariable Long subjectId) {
        try {
            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new RuntimeException("Subject not found"));

            // Obtener estudiantes que tienen esta asignatura en su lista de subjects
            List<Student> enrolledStudents = studentRepository.findAll().stream()
                    .filter(student -> student.getSubjects() != null &&
                            student.getSubjects().stream()
                                    .anyMatch(s -> s.getId().equals(subjectId)))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(enrolledStudents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener estudiantes que pueden ser calificados (sin nota aún)
     */
    @GetMapping("/subject/{subjectId}/gradable-students")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<Student>> getGradableStudents(@PathVariable Long subjectId) {
        try {
            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new RuntimeException("Subject not found"));

            // Obtener estudiantes inscritos que NO tienen nota en esta asignatura
            List<Student> gradableStudents = studentRepository.findAll().stream()
                    .filter(student -> {
                        // Verificar que está inscrito
                        boolean isEnrolled = student.getSubjects() != null &&
                                student.getSubjects().stream()
                                        .anyMatch(s -> s.getId().equals(subjectId));

                        // Verificar que NO tiene nota
                        boolean hasGrade = student.getGrades() != null &&
                                student.getGrades().stream()
                                        .anyMatch(grade -> grade.getSubject().getId().equals(subjectId));

                        return isEnrolled && !hasGrade;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(gradableStudents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Profesor asigna nota
     */
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> createGrade(@RequestParam Long studentId,
                                         @RequestParam Long subjectId,
                                         @RequestParam Double value,
                                         Authentication authentication) {

        try {
            // Obtener automáticamente el profesor del usuario autenticado
            String teacherUsername = authentication.getName();
            User teacher = userRepository.findByUsername(teacherUsername)
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new RuntimeException("Subject not found"));

            Grade grade = gradeService.assignGrade(student, subject, teacher, value);
            return ResponseEntity.ok(grade);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Internal server error");
        }
    }

    /**
     * ✅ NUEVO: Profesor actualiza una nota existente
     */
    @PutMapping("/{gradeId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, Object>> updateGrade(@PathVariable Long gradeId,
                                                           @RequestParam Double value) {
        try {
            Grade updatedGrade = gradeService.updateGrade(gradeId, value);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Grade updated successfully");
            response.put("status", "success");
            response.put("grade", updatedGrade);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("status", "error");

            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Internal server error");
            errorResponse.put("status", "error");

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * ✅ NUEVO: Profesor obtiene una nota específica por ID
     */
    @GetMapping("/{gradeId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Grade> getGradeById(@PathVariable Long gradeId) {
        try {
            Grade grade = gradeService.getGradeById(gradeId);
            return ResponseEntity.ok(grade);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Endpoint alternativo para asignar nota
     */
    @PostMapping("/student/{studentId}/subject/{subjectId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> assignGradeToStudentInSubject(@PathVariable Long studentId,
                                                           @PathVariable Long subjectId,
                                                           @RequestParam Double value,
                                                           Authentication authentication) {

        try {
            String teacherUsername = authentication.getName();
            User teacher = userRepository.findByUsername(teacherUsername)
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new RuntimeException("Subject not found"));

            Grade grade = gradeService.assignGrade(student, subject, teacher, value);
            return ResponseEntity.ok(grade);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Internal server error");
        }
    }

    /**
     * Profesor: Ve todas las notas (solo disponible si el método existe en el servicio)
     */
    @GetMapping
    @PreAuthorize("hasRole('TEACHER')")
    public List<Grade> getAllGrades() {
        return gradeService.getAllGrades();
    }

    /**
     * ✅ NUEVO: Profesor ve todas las notas con información completa
     */
    @GetMapping("/detailed")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<Map<String, Object>>> getAllGradesDetailed() {
        try {
            List<Map<String, Object>> detailedGrades = gradeService.getAllGradesDetailed();
            return ResponseEntity.ok(detailedGrades);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Verificar si un estudiante está inscrito en una asignatura
     */
    @GetMapping("/check-enrollment")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Boolean> checkStudentEnrollment(@RequestParam Long studentId,
                                                          @RequestParam Long subjectId) {
        try {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            // Verificar inscripción usando la lógica del repositorio
            boolean isEnrolled = student.getSubjects() != null &&
                    student.getSubjects().stream()
                            .anyMatch(s -> s.getId().equals(subjectId));

            return ResponseEntity.ok(isEnrolled);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}