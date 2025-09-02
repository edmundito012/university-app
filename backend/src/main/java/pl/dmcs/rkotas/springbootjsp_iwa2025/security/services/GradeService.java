package pl.dmcs.rkotas.springbootjsp_iwa2025.security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Grade;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.User;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.GradeRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.StudentRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GradeService {

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private StudentRepository studentRepository;

    public List<Grade> getGradesByStudent(Student student) {
        return gradeRepository.findByStudent(student);
    }

    public List<Grade> getAllGrades() {
        return gradeRepository.findAll();
    }

    public Grade getGradeByStudentAndSubject(String username, Long subjectId) {
        Student student = studentRepository.findByUser_Username(username)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return student.getGrades().stream()
                .filter(grade -> grade.getSubject().getId().equals(subjectId))
                .findFirst()
                .orElse(null);
    }

    /**
     * ✅ MÉTODO SIMPLIFICADO: Solo usa JPA, sin SQL nativo
     */
    public Grade assignGrade(Student student, Subject subject, User teacher, Double value) {
        // ✅ VALIDACIÓN: Verificar inscripción usando JPA puro
        boolean isEnrolled = studentRepository.isStudentEnrolledInSubject(student.getId(), subject.getId());

        System.out.println("DEBUG: Student " + student.getId() + " enrolled in subject " + subject.getId() + ": " + isEnrolled);

        if (!isEnrolled) {
            throw new RuntimeException(
                    String.format("Cannot assign grade: Student '%s' is not enrolled in subject '%s'. " +
                                    "Student must be enrolled before receiving a grade.",
                            student.getUser().getUsername(),
                            subject.getName())
            );
        }

        // ✅ VALIDACIÓN: Verificar que no exista ya una nota
        boolean gradeExists = gradeRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId());

        if (gradeExists) {
            throw new RuntimeException(
                    String.format("Grade already exists for student '%s' in subject '%s'. " +
                                    "Use update method instead.",
                            student.getUser().getUsername(),
                            subject.getName())
            );
        }

        //  Rango de nota válido
        if (value < 0 || value > 10) {
            throw new RuntimeException("Grade value must be between 0 and 10");
        }

        System.out.println("DEBUG: All validations passed. Creating grade...");

        // Crear y guardar la nota
        Grade grade = new Grade();
        grade.setStudent(student);
        grade.setSubject(subject);
        grade.setTeacher(teacher);
        grade.setValue(value);
        grade.setDate(LocalDate.now());

        return gradeRepository.save(grade);
    }

    /**
     * Actualizar una nota existente
     */
    public Grade updateGrade(Long gradeId, Double newValue) {
        // Validar que la nota existe
        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new RuntimeException("Grade not found with ID: " + gradeId));

        // Validar rango de nota
        if (newValue < 0 || newValue > 10) {
            throw new RuntimeException("Grade value must be between 0 and 10");
        }

        // Actualizar la nota
        grade.setValue(newValue);
        grade.setDate(LocalDate.now()); // Actualizar fecha de modificación

        System.out.println("DEBUG: Updating grade ID " + gradeId + " to value " + newValue);

        return gradeRepository.save(grade);
    }

    /**
     *  Obtener una nota específica por ID
     */
    public Grade getGradeById(Long gradeId) {
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new RuntimeException("Grade not found with ID: " + gradeId));
    }

    /**
     * Eliminar una nota (si fuera necesario en el futuro)
     */
    public boolean deleteGrade(Long gradeId) {
        if (!gradeRepository.existsById(gradeId)) {
            throw new RuntimeException("Grade not found with ID: " + gradeId);
        }

        gradeRepository.deleteById(gradeId);
        return true;
    }

    /**
     * Obtener todas las notas con información completa del estudiante
     * Construye manualmente la respuesta para evitar problemas de @JsonIgnore
     */
    public List<Map<String, Object>> getAllGradesDetailed() {
        List<Grade> grades = gradeRepository.findAll();

        return grades.stream().map(grade -> {
            Map<String, Object> gradeData = new HashMap<>();
            gradeData.put("id", grade.getId());
            gradeData.put("value", grade.getValue());
            gradeData.put("date", grade.getDate());

            // Información del estudiante construida manualmente
            Student student = grade.getStudent();
            Map<String, Object> studentData = new HashMap<>();
            studentData.put("id", student.getId());

            User user = student.getUser();
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("firstname", user.getFirstname());
            userData.put("lastname", user.getLastname());
            userData.put("email", user.getEmail());
            userData.put("telephone", user.getTelephone());

            studentData.put("user", userData);
            gradeData.put("student", studentData);

            // Información de la asignatura
            Subject subject = grade.getSubject();
            Map<String, Object> subjectData = new HashMap<>();
            subjectData.put("id", subject.getId());
            subjectData.put("name", subject.getName());
            subjectData.put("description", subject.getDescription());

            gradeData.put("subject", subjectData);

            return gradeData;
        }).collect(Collectors.toList());
    }
}