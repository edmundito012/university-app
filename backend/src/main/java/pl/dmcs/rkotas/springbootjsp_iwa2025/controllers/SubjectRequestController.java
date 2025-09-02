package pl.dmcs.rkotas.springbootjsp_iwa2025.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.SubjectRequest;
import pl.dmcs.rkotas.springbootjsp_iwa2025.security.services.SubjectRequestService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/subject-requests")
@CrossOrigin(origins = "http://localhost:4200")
public class SubjectRequestController {

    @Autowired
    private SubjectRequestService requestService;

    // ========== ENDPOINTS PARA ESTUDIANTES ==========

    /**
     * Estudiante: Solicita unirse a una asignatura
     */
    @PostMapping("/request/{subjectId}")
    @PreAuthorize("hasRole('STUDENT')")
    public SubjectRequest requestSubject(@PathVariable Long subjectId, Authentication authentication) {
        String username = authentication.getName();
        return requestService.requestSubject(username, subjectId);
    }

    /**
     * Estudiante: Endpoint alternativo más simple para solicitar asignatura
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public SubjectRequest requestSubjectSimple(@RequestBody Map<String, Long> request,
                                               Authentication authentication) {
        String username = authentication.getName();
        Long subjectId = request.get("subjectId");
        return requestService.requestSubject(username, subjectId);
    }

    /**
     * Estudiante: Ve sus propias solicitudes
     */
    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('STUDENT')")
    public List<SubjectRequest> getMyRequests(Authentication authentication) {
        String username = authentication.getName();
        return requestService.getRequestsByStudent(username);
    }

    /**
     * Estudiante: Cancelar una solicitud propia (solo si está pendiente)
     */
    @DeleteMapping("/{requestId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> cancelMyRequest(@PathVariable Long requestId,
                                                  Authentication authentication) {
        String username = authentication.getName();

        try {
            boolean cancelled = requestService.cancelStudentRequest(requestId, username);
            if (cancelled) {
                return ResponseEntity.ok("Request cancelled successfully");
            } else {
                return ResponseEntity.badRequest().body("Cannot cancel this request");
            }
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ========== ENDPOINTS PARA PROFESORES ==========

    /**
     * Profesor: Ve todas las solicitudes pendientes
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('TEACHER')")
    public List<SubjectRequest> getPendingRequests() {
        return requestService.getPendingRequests();
    }

    /**
     * Profesor: Ve solicitudes para una asignatura específica
     */
    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("hasRole('TEACHER')")
    public List<SubjectRequest> getRequestsBySubject(@PathVariable Long subjectId) {
        return requestService.getRequestsBySubject(subjectId);
    }

    /**
     * Profesor: Acepta una solicitud
     */
    @PutMapping("/{requestId}/accept")
    @PreAuthorize("hasRole('TEACHER')")
    public SubjectRequest acceptRequest(@PathVariable Long requestId, Authentication authentication) {
        String teacherUsername = authentication.getName();
        return requestService.acceptRequest(requestId, teacherUsername);
    }

    /**
     * Profesor: Rechaza una solicitud
     */
    @PutMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('TEACHER')")
    public SubjectRequest rejectRequest(@PathVariable Long requestId, Authentication authentication) {
        String teacherUsername = authentication.getName();
        return requestService.rejectRequest(requestId, teacherUsername);
    }

    /**
     * Profesor añade directamente un estudiante a una asignatura
     */
    @PostMapping("/add-student")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, String>> addStudentToSubject(@RequestParam Long studentId, @RequestParam Long subjectId) {
        try {
            requestService.addStudentToSubject(studentId, subjectId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Student added to subject successfully");
            response.put("status", "success");

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("status", "error");

            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Internal server error");
            errorResponse.put("status", "error");

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * ✅ NUEVO: Profesor remueve un estudiante de una asignatura
     */
    @DeleteMapping("/remove-student")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, String>> removeStudentFromSubject(@RequestParam Long studentId, @RequestParam Long subjectId) {
        try {
            requestService.removeStudentFromSubject(studentId, subjectId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Student removed from subject successfully");
            response.put("status", "success");

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("status", "error");

            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Internal server error");
            errorResponse.put("status", "error");

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}