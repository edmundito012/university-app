package pl.dmcs.rkotas.springbootjsp_iwa2025.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Address;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.User;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.StudentRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.UserRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.security.services.StudentService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "http://localhost:4200")
public class StudentRESTController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentService studentService;

    // ========== ENDPOINTS PARA PROFESORES ==========

    @GetMapping
    @PreAuthorize("hasRole('TEACHER')")
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        return optionalStudent.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * ✅ CORREGIDO: Eliminar estudiante con respuesta JSON apropiada
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable Long id) {
        Map<String, String> response = new HashMap<>();

        try {
            System.out.println("=== CONTROLLER: Starting delete for student ID: " + id + " ===");

            if (!studentRepository.existsById(id)) {
                System.out.println("CONTROLLER: Student not found with ID: " + id);
                response.put("status", "error");
                response.put("message", "Student not found");
                return ResponseEntity.notFound().build();
            }

            // Llamar al servicio que funciona correctamente
            studentService.deleteStudentWithDependencies(id);

            System.out.println("CONTROLLER: Student deleted successfully via service");

            // Respuesta JSON exitosa
            response.put("status", "success");
            response.put("message", "Student deleted successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("CONTROLLER: ❌ Error in delete endpoint: " + e.getMessage());
            e.printStackTrace();

            response.put("status", "error");
            response.put("message", "Failed to delete student: " + e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Student> updateStudentPartially(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        if (optionalStudent.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Student student = optionalStudent.get();
        User user = student.getUser();

        if (user == null) {
            user = new User();
            student.setUser(user);
        }

        Address address = user.getAddress();
        if (address == null) {
            address = new Address();
            user.setAddress(address);
        }

        // Campos personales
        if (updates.containsKey("firstname")) {
            user.setFirstname((String) updates.get("firstname"));
        }
        if (updates.containsKey("lastname")) {
            user.setLastname((String) updates.get("lastname"));
        }
        if (updates.containsKey("email")) {
            user.setEmail((String) updates.get("email"));
        }
        if (updates.containsKey("telephone")) {
            user.setTelephone((String) updates.get("telephone"));
        }

        // Dirección
        if (updates.containsKey("city")) {
            address.setCity((String) updates.get("city"));
        }
        if (updates.containsKey("street")) {
            address.setStreet((String) updates.get("street"));
        }
        if (updates.containsKey("number")) {
            address.setNumber((String) updates.get("number"));
        }
        if (updates.containsKey("postalCode")) {
            address.setPostalCode((String) updates.get("postalCode"));
        }

        studentRepository.save(student);
        return ResponseEntity.ok(student);
    }

    // ========== ENDPOINTS PARA ESTUDIANTES ==========

    /**
     * Estudiante: Obtener su propia información
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Student> getMyProfile(Authentication authentication) {
        String username = authentication.getName();
        Optional<Student> optionalStudent = studentRepository.findByUser_Username(username);
        return optionalStudent.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Estudiante: Actualizar su propia información
     */
    @PatchMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Student> updateMyProfile(@RequestBody Map<String, Object> updates,
                                                   Authentication authentication) {
        String username = authentication.getName();
        Optional<Student> optionalStudent = studentRepository.findByUser_Username(username);

        if (optionalStudent.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Student student = optionalStudent.get();
        User user = student.getUser();

        if (user == null) {
            return ResponseEntity.badRequest().build();
        }

        Address address = user.getAddress();
        if (address == null) {
            address = new Address();
            user.setAddress(address);
        }

        // Solo permitir actualizar ciertos campos para seguridad
        if (updates.containsKey("firstname")) {
            user.setFirstname((String) updates.get("firstname"));
        }
        if (updates.containsKey("lastname")) {
            user.setLastname((String) updates.get("lastname"));
        }
        if (updates.containsKey("email")) {
            user.setEmail((String) updates.get("email"));
        }
        if (updates.containsKey("telephone")) {
            user.setTelephone((String) updates.get("telephone"));
        }

        // Campos de dirección
        if (updates.containsKey("city")) {
            address.setCity((String) updates.get("city"));
        }
        if (updates.containsKey("street")) {
            address.setStreet((String) updates.get("street"));
        }
        if (updates.containsKey("number")) {
            address.setNumber((String) updates.get("number"));
        }
        if (updates.containsKey("postalCode")) {
            address.setPostalCode((String) updates.get("postalCode"));
        }

        studentRepository.save(student);
        return ResponseEntity.ok(student);
    }

    /**
     * Estudiante: Obtener las asignaturas en las que está inscrito
     */
    @GetMapping("/me/subjects")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Set<Subject>> getMySubjects(Authentication authentication) {
        String username = authentication.getName();
        Optional<Student> optionalStudent = studentRepository.findByUser_Username(username);

        if (optionalStudent.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Student student = optionalStudent.get();
        return ResponseEntity.ok(student.getSubjects());
    }
}