package pl.dmcs.rkotas.springbootjsp_iwa2025.security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.StudentRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.SubjectRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private StudentRepository studentRepository;

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Subject createSubject(Subject subject) {
        return subjectRepository.save(subject);
    }

    public Optional<Subject> getSubjectById(Long id) {
        return subjectRepository.findById(id);
    }

    public Set<Subject> getSubjectsByUsername(String username) {
        Student student = studentRepository.findByUser_Username(username)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return student.getSubjects();
    }

    public Set<Subject> getSubjectsByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return student.getSubjects();
    }

    /**
     *  Obtener asignaturas con conteo de estudiantes
     * Evita problemas de @JsonIgnore calculando manualmente
     */
    public List<Map<String, Object>> getAllSubjectsWithStudentCount() {
        List<Subject> subjects = subjectRepository.findAll();

        return subjects.stream().map(subject -> {
            Map<String, Object> subjectData = new HashMap<>();
            subjectData.put("id", subject.getId());
            subjectData.put("name", subject.getName());
            subjectData.put("description", subject.getDescription());

            // Contar estudiantes manualmente para evitar bucles JSON
            long studentCount = studentRepository.findAll().stream()
                    .filter(student -> student.getSubjects() != null &&
                            student.getSubjects().stream()
                                    .anyMatch(s -> s.getId().equals(subject.getId())))
                    .count();

            subjectData.put("studentCount", studentCount);

            // ✅ Lista de estudiantes básica (solo info necesaria)
            List<Map<String, Object>> studentsBasic = studentRepository.findAll().stream()
                    .filter(student -> student.getSubjects() != null &&
                            student.getSubjects().stream()
                                    .anyMatch(s -> s.getId().equals(subject.getId())))
                    .map(student -> {
                        Map<String, Object> studentBasic = new HashMap<>();
                        studentBasic.put("id", student.getId());
                        if (student.getUser() != null) {
                            Map<String, Object> userBasic = new HashMap<>();
                            userBasic.put("id", student.getUser().getId());
                            userBasic.put("username", student.getUser().getUsername());
                            userBasic.put("firstname", student.getUser().getFirstname());
                            userBasic.put("lastname", student.getUser().getLastname());
                            userBasic.put("email", student.getUser().getEmail());
                            studentBasic.put("user", userBasic);
                        }
                        return studentBasic;
                    })
                    .collect(Collectors.toList());

            subjectData.put("students", studentsBasic);

            return subjectData;
        }).collect(Collectors.toList());
    }
}