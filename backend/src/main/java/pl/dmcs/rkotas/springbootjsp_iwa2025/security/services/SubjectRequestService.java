package pl.dmcs.rkotas.springbootjsp_iwa2025.security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.dmcs.rkotas.springbootjsp_iwa2025.model.*;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.GradeRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.StudentRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.SubjectRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.SubjectRequestRepository;
import pl.dmcs.rkotas.springbootjsp_iwa2025.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SubjectRequestService {

    @Autowired
    private SubjectRequestRepository requestRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GradeRepository gradeRepository; //    Para eliminar notas

    /**
     * Estudiante solicita unirse a una asignatura
     */
    public SubjectRequest requestSubject(String studentUsername, Long subjectId) {
        Student student = studentRepository.findByUser_Username(studentUsername)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        // Verificar si ya está inscrito
        if (student.getSubjects().contains(subject)) {
            throw new RuntimeException("Student is already enrolled in this subject");
        }

        // Verificar si ya hay una solicitud pendiente
        Optional<SubjectRequest> existingRequest = requestRepository
                .findByStudentAndSubjectAndStatus(student, subject, SubjectRequest.RequestStatus.PENDING);

        if (existingRequest.isPresent()) {
            throw new RuntimeException("Request already exists for this subject");
        }

        SubjectRequest request = new SubjectRequest();
        request.setStudent(student);
        request.setSubject(subject);
        request.setStatus(SubjectRequest.RequestStatus.PENDING);
        request.setRequestDate(LocalDateTime.now());

        return requestRepository.save(request);
    }

    /**
     * Estudiante cancela su propia solicitud (solo si está pendiente)
     */
    public boolean cancelStudentRequest(Long requestId, String studentUsername) {
        Optional<SubjectRequest> optionalRequest = requestRepository.findById(requestId);

        if (optionalRequest.isEmpty()) {
            throw new RuntimeException("Request not found");
        }

        SubjectRequest request = optionalRequest.get();

        // Verificar que la solicitud pertenece al estudiante
        if (!request.getStudent().getUser().getUsername().equals(studentUsername)) {
            throw new RuntimeException("Unauthorized: This request doesn't belong to you");
        }

        // Solo permitir cancelar si está pendiente
        if (request.getStatus() != SubjectRequest.RequestStatus.PENDING) {
            return false; // No se puede cancelar
        }

        // Cancelar (eliminar) la solicitud
        requestRepository.delete(request);
        return true;
    }

    /**
     * Profesor acepta una solicitud
     */
    public SubjectRequest acceptRequest(Long requestId, String teacherUsername) {
        SubjectRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        User teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        request.setStatus(SubjectRequest.RequestStatus.ACCEPTED);
        request.setResponseDate(LocalDateTime.now());
        request.setTeacher(teacher);

        // Añadir estudiante a la asignatura
        Student student = request.getStudent();
        Subject subject = request.getSubject();
        student.getSubjects().add(subject);
        studentRepository.save(student);

        return requestRepository.save(request);
    }

    /**
     * Profesor rechaza una solicitud
     */
    public SubjectRequest rejectRequest(Long requestId, String teacherUsername) {
        SubjectRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        User teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        request.setStatus(SubjectRequest.RequestStatus.REJECTED);
        request.setResponseDate(LocalDateTime.now());
        request.setTeacher(teacher);

        return requestRepository.save(request);
    }

    /**
     * Profesor añade directamente un estudiante a una asignatura
     */
    public void addStudentToSubject(Long studentId, Long subjectId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (!student.getSubjects().contains(subject)) {
            student.getSubjects().add(subject);
            studentRepository.save(student);
        }
    }

    /**
     *  Profesor remueve un estudiante de una asignatura
     */
    public void removeStudentFromSubject(Long studentId, Long subjectId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        // Verificar que el estudiante está inscrito en la asignatura
        if (!student.getSubjects().contains(subject)) {
            throw new RuntimeException("Student is not enrolled in this subject");
        }

        //
        List<Grade> gradesToDelete = gradeRepository.findByStudentIdAndSubjectId(studentId, subjectId);
        if (!gradesToDelete.isEmpty()) {
            gradeRepository.deleteAll(gradesToDelete);
            System.out.println("DEBUG: Deleted " + gradesToDelete.size() + " grades for student " + studentId + " in subject " + subjectId);
        }

        // Remover la asignatura del estudiante
        student.getSubjects().remove(subject);
        studentRepository.save(student);

        System.out.println("DEBUG: Student " + studentId + " removed from subject " + subjectId);
    }

    /**
     * Ver todas las solicitudes pendientes
     */
    public List<SubjectRequest> getPendingRequests() {
        return requestRepository.findByStatus(SubjectRequest.RequestStatus.PENDING);
    }

    /**
     * Ver solicitudes de un estudiante
     */
    public List<SubjectRequest> getRequestsByStudent(String studentUsername) {
        Student student = studentRepository.findByUser_Username(studentUsername)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return requestRepository.findByStudent(student);
    }

    /**
     * Ver solicitudes para una asignatura específica
     */
    public List<SubjectRequest> getRequestsBySubject(Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        return requestRepository.findBySubject(subject);
    }
}