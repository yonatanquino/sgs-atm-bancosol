package com.example.sgsatm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true, length = 20)
    private String ci;

    private String email;

    @Column(name = "phone_number", length = 30)
    private String phoneNumber;

    @Column(name = "document_front_path")
    private String documentFrontPath;

    @Column(name = "document_back_path")
    private String documentBackPath;

    @Column(name = "encrypted_pin", nullable = false)
    private String encryptedPin;

    @Column(name = "failed_attempts")
    private Integer failedAttempts = 0;

    @Column(name = "is_blocked")
    private Boolean blocked = false;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new LinkedHashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getCi() { return ci; }
    public void setCi(String ci) { this.ci = ci; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getDocumentFrontPath() { return documentFrontPath; }
    public void setDocumentFrontPath(String documentFrontPath) { this.documentFrontPath = documentFrontPath; }
    public String getDocumentBackPath() { return documentBackPath; }
    public void setDocumentBackPath(String documentBackPath) { this.documentBackPath = documentBackPath; }
    public String getEncryptedPin() { return encryptedPin; }
    public void setEncryptedPin(String encryptedPin) { this.encryptedPin = encryptedPin; }
    public Integer getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(Integer failedAttempts) { this.failedAttempts = failedAttempts; }
    public Boolean getBlocked() { return blocked; }
    public void setBlocked(Boolean blocked) { this.blocked = blocked; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    @Transient
    public String getFullName() { return firstName + " " + lastName; }

    @Transient
    public boolean isAdmin() {
        return roles != null && roles.stream().anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getRoleName()));
    }
}
