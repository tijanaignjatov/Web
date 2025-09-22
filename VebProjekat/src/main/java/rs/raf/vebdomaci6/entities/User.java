package rs.raf.vebdomaci6.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.Objects;

public class User {

    public enum Role { ADMIN, EVENT_CREATOR }
    public enum Status { ACTIVE, INACTIVE }

    private Long id;
    private String email;
    private String firstName;
    private String lastName;

    @JsonIgnore
    private String passwordHash;

    private Role role;
    private Status status;

    private LocalDateTime createdAt;

    public User() {}

    public User(Long id, String email, String firstName, String lastName,
                String passwordHash, Role role, Status status, LocalDateTime createdAt) {
        this.id = id;
        setEmail(email);
        this.firstName = firstName;
        this.lastName = lastName;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = (email == null) ? null : email.trim().toLowerCase();
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return status == Status.ACTIVE; }
    public boolean isAdmin()  { return role == Role.ADMIN; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User that = (User) o;
        return id != null && id.equals(that.id);
    }
    @Override public int hashCode() { return Objects.hashCode(id); }

    @Override public String toString() {
        return "User{id=" + id + ", email='" + email + "', role=" + role + ", status=" + status + "}";
    }
}
