package pl.dmcs.rkotas.springbootjsp_iwa2025.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank
    @Size(min = 6, max = 100)
    @JsonIgnore  // ⬅️ NUNCA EXPONER PASSWORD
    private String password;

    // Información personal
    private String firstname;
    private String lastname;
    private String email;
    private String telephone;

    // ✅ CORREGIDO: Dirección con cascade ALL para manejar eliminación
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;

    // ✅ CORREGIDO: Roles con cascade solo PERSIST y MERGE (no eliminar roles)
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    // ✅ CORREGIDO: Notas dadas SIN cascade (las notas se manejan por separado)
    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
    @JsonIgnore  // ⬅️ EVITA BUCLE: User → gradesGiven → teacher
    private Set<Grade> gradesGiven;

    // ==== CONSTRUCTORES ====

    public User() {}

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // ==== GETTERS & SETTERS ====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public Set<Grade> getGradesGiven() {
        return gradesGiven;
    }

    public void setGradesGiven(Set<Grade> gradesGiven) {
        this.gradesGiven = gradesGiven;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }
}