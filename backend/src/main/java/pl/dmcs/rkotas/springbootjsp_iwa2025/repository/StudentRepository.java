package pl.dmcs.rkotas.springbootjsp_iwa2025.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student,Long>{
    List<Student> findAll();
    Optional<Student> findByUser_Username(String username);
    Optional<Student> findByUser_Email(String email);

    // ✅ SOLO JPA: Sin SQL nativo, usa las relaciones del modelo
    @Query("SELECT COUNT(s) > 0 FROM Student s JOIN s.subjects sub WHERE s.id = :studentId AND sub.id = :subjectId")
    boolean isStudentEnrolledInSubject(@Param("studentId") Long studentId, @Param("subjectId") Long subjectId);

    // ✅ Encuentra estudiantes inscritos en una asignatura
    @Query("SELECT s FROM Student s JOIN s.subjects sub WHERE sub.id = :subjectId")
    List<Student> findBySubjectsContaining(@Param("subjectId") Long subjectId);
}