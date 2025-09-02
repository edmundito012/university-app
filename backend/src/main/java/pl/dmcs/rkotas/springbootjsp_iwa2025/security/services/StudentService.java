package pl.dmcs.rkotas.springbootjsp_iwa2025.security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Grade;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.SubjectRequest;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.StudentRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.GradeRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.SubjectRequestRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.UserRepository;

import java.util.List;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private SubjectRequestRepository subjectRequestRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     *  Eliminar estudiante con todas sus dependencias
     */
    @Transactional
    public void deleteStudentWithDependencies(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));

        System.out.println("DEBUG: Starting deletion process for student ID: " + studentId);

        try {
            //  Remover al estudiante de todas las asignaturas PRIMERO
            if (student.getSubjects() != null && !student.getSubjects().isEmpty()) {
                System.out.println("DEBUG: Removing student from " + student.getSubjects().size() + " subjects");
                student.getSubjects().clear();
                studentRepository.saveAndFlush(student);
            }

            //  Eliminar todas las solicitudes del estudiante
            List<SubjectRequest> requests = subjectRequestRepository.findByStudent(student);
            if (!requests.isEmpty()) {
                System.out.println("DEBUG: Deleting " + requests.size() + " subject requests for student " + studentId);
                subjectRequestRepository.deleteAll(requests);
            }

            // Eliminar todas las notas del estudiante
            List<Grade> grades = gradeRepository.findByStudent(student);
            if (!grades.isEmpty()) {
                System.out.println("DEBUG: Deleting " + grades.size() + " grades for student " + studentId);
                gradeRepository.deleteAll(grades);
            }

            //  Eliminar el estudiante
            System.out.println("DEBUG: Deleting student entity");
            studentRepository.delete(student);

            // NO ELIMINAR EL USUARIO - dejar que maneje sus propios roles
            if (student.getUser() != null) {
                Long userId = student.getUser().getId();
                System.out.println("DEBUG: Keeping user " + userId + " (has other roles or multiple roles)");
            }

            System.out.println("DEBUG: Student deletion completed successfully");

        } catch (Exception e) {
            System.err.println("ERROR during student deletion: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to delete student: " + e.getMessage(), e);
        }
    }

    /**
     *  Verificar si un estudiante puede ser eliminado
     */
    public boolean canDeleteStudent(Long studentId) {
        try {
            return studentRepository.existsById(studentId);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     *  Obtener información de dependencias antes de eliminar
     */
    public String getStudentDependenciesInfo(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        int gradesCount = gradeRepository.findByStudent(student).size();
        int requestsCount = subjectRequestRepository.findByStudent(student).size();
        int subjectsCount = student.getSubjects() != null ? student.getSubjects().size() : 0;

        return String.format("Student has %d grades, %d subject requests, and is enrolled in %d subjects. " +
                        "All these will be deleted.",
                gradesCount, requestsCount, subjectsCount);
    }
}