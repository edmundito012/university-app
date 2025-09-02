package pl.dmcs.rkotas.springbootjsp_iwa2025.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Set;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // AGREGAR ESTE CAMPO que falta
    private String description;

    // Relación N:M con Student
    @ManyToMany(mappedBy = "subjects")
    @JsonIgnore  // Evita referencias circulares
    private Set<Student> students;

    // Relación 1:N con Grade
    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL)
    @JsonIgnore  // AGREGAR TAMBIÉN AQUÍ para evitar bucles
    private Set<Grade> grades;

    // ========== GETTERS Y SETTERS ==========

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // AGREGAR GETTER Y SETTER para description
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<Student> getStudents() {
        return students;
    }

    public void setStudents(Set<Student> students) {
        this.students = students;
    }

    public Set<Grade> getGrades() {
        return grades;
    }

    public void setGrades(Set<Grade> grades) {
        this.grades = grades;
    }
}