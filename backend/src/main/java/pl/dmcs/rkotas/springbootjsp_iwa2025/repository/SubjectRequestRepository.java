package pl.dmcs.rkotas.springbootjsp_iwa2025.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.SubjectRequest;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRequestRepository extends JpaRepository<SubjectRequest, Long> {

    // Buscar solicitudes por estudiante
    List<SubjectRequest> findByStudent(Student student);

    // Buscar solicitudes por asignatura
    List<SubjectRequest> findBySubject(Subject subject);

    // Buscar solicitudes pendientes
    List<SubjectRequest> findByStatus(SubjectRequest.RequestStatus status);

    // Verificar si ya existe una solicitud pendiente
    Optional<SubjectRequest> findByStudentAndSubjectAndStatus(
            Student student,
            Subject subject,
            SubjectRequest.RequestStatus status
    );

    // Buscar solicitudes de un estudiante por estado
    List<SubjectRequest> findByStudentAndStatus(Student student, SubjectRequest.RequestStatus status);
}