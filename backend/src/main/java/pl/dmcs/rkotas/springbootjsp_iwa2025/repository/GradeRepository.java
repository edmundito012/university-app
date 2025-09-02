package pl.dmcs.rkotas.springbootjsp_iwa2025.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Grade;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Student;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.Subject;

import java.util.List;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudent(Student student);
    List<Grade> findBySubject(Subject subject);

    // ✅ NUEVO: Verifica si ya existe una nota para un estudiante en una asignatura
    @Query("SELECT COUNT(g) > 0 FROM Grade g WHERE g.student.id = :studentId AND g.subject.id = :subjectId")
    boolean existsByStudentIdAndSubjectId(@Param("studentId") Long studentId, @Param("subjectId") Long subjectId);
    List<Grade> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
}