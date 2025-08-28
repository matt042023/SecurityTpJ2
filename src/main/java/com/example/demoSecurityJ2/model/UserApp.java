package com.example.demoSecurityJ2.model;

import jakarta.persistence.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Modèle UserApp pour l'authentification JWT
 * Utilisé dans les parties 2 et 3 du TP
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@Entity
@Table(name = "user_app")
public class UserApp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column
    private String email;

    @Column
    private String role = "USER";

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    // Constructeurs
    public UserApp() {
        this.createdAt = java.time.LocalDateTime.now();
    }

    public UserApp(String username, String password) {
        this();
        this.username = username;
        this.password = password;
    }

    public UserApp(String username, String password, String email) {
        this(username, password);
        this.email = email;
    }

    // Getters et Setters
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Méthodes utilitaires

    /**
     * Hash le mot de passe avec BCrypt
     */
    public void hashPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        this.password = encoder.encode(this.password);
    }

    /**
     * Vérifie si un mot de passe correspond à celui hashé
     * @param plainPassword mot de passe en clair
     * @return true si correspond, false sinon
     */
    public boolean checkPassword(String plainPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.matches(plainPassword, this.password);
    }

    /**
     * Crée un utilisateur avec mot de passe hashé
     * @param username nom d'utilisateur
     * @param plainPassword mot de passe en clair
     * @return UserApp avec mot de passe hashé
     */
    public static UserApp createWithHashedPassword(String username, String plainPassword) {
        UserApp user = new UserApp(username, plainPassword);
        user.hashPassword();
        return user;
    }

    /**
     * Crée un utilisateur avec mot de passe hashé et email
     * @param username nom d'utilisateur
     * @param plainPassword mot de passe en clair
     * @param email email
     * @return UserApp avec mot de passe hashé
     */
    public static UserApp createWithHashedPassword(String username, String plainPassword, String email) {
        UserApp user = new UserApp(username, plainPassword, email);
        user.hashPassword();
        return user;
    }

    @Override
    public String toString() {
        return "UserApp{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserApp userApp = (UserApp) o;
        return java.util.Objects.equals(username, userApp.username);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(username);
    }
}
