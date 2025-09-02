package pl.dmcs.rkotas.springbootjsp_iwa2025.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.security.services.SubjectService;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/subjects")
@CrossOrigin(origins = "http://localhost:4200")
public class SubjectController {

    @Autowired
    private SubjectService subjectService;

    // ========== ENDPOINTS PARA PROFESORES ==========

    /**
     * Profesor: Ve todas las asignaturas del sistema
     */
    @GetMapping
    @PreAuthorize("hasRole('TEACHER')")
    public List<Subject> getAllSubjects() {
        return subjectService.getAllSubjects();
    }

    /**
     * ✅ NUEVO: Profesor ve asignaturas con conteo de estudiantes
     */
    @GetMapping("/detailed")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<Map<String, Object>>> getAllSubjectsDetailed() {
        try {
            List<Map<String, Object>> detailedSubjects = subjectService.getAllSubjectsWithStudentCount();
            return ResponseEntity.ok(detailedSubjects);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Profesor: Crea una nueva asignatura
     */
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Subject createSubject(@RequestBody Subject subject) {
        return subjectService.createSubject(subject);
    }

    /**
     * Profesor: Ve una asignatura específica por ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Subject getSubjectById(@PathVariable Long id) {
        return subjectService.getSubjectById(id).orElseThrow();
    }

    /**
     * Profesor: Ve los estudiantes de una asignatura específica
     */
    @GetMapping("/{id}/students")
    @PreAuthorize("hasRole('TEACHER')")
    public Set<Student> getStudentsBySubject(@PathVariable Long id) {
        Subject subject = subjectService.getSubjectById(id).orElseThrow();
        return subject.getStudents();
    }

    /**
     * Profesor: Ve las asignaturas de un estudiante específico
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('TEACHER')")
    public Set<Subject> getSubjectsByStudent(@PathVariable Long studentId) {
        return subjectService.getSubjectsByStudent(studentId);
    }

    // ========== ENDPOINTS PARA ESTUDIANTES ==========

    /**
     * Estudiante: Ve solo sus propias asignaturas (en las que está inscrito)
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public Set<Subject> getMySubjects(Authentication authentication) {
        String username = authentication.getName();
        return subjectService.getSubjectsByUsername(username);
    }

    /**
     * Estudiante: Ve todas las asignaturas disponibles (para poder solicitar unirse)
     */
    @GetMapping("/available")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Subject> getAllAvailableSubjects() {
        return subjectService.getAllSubjects();
    }
}