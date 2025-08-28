package com.example.demoSecurityJ2.repository;

import com.example.demoSecurityJ2.model.UserApp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour la gestion des utilisateurs UserApp
 * Partie 3 du TP 2c - Authentification avec base de données
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@Repository
public interface UserAppRepository extends JpaRepository<UserApp, Long> {

    /**
     * Trouve un utilisateur par son nom d'utilisateur
     * @param username nom d'utilisateur
     * @return Optional<UserApp>
     */
    Optional<UserApp> findByUsername(String username);

    /**
     * Vérifie si un nom d'utilisateur existe déjà
     * @param username nom d'utilisateur à vérifier
     * @return true si existe, false sinon
     */
    boolean existsByUsername(String username);

    /**
     * Trouve un utilisateur par email
     * @param email email à rechercher
     * @return Optional<UserApp>
     */
    Optional<UserApp> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà
     * @param email email à vérifier
     * @return true si existe, false sinon
     */
    boolean existsByEmail(String email);

    /**
     * Trouve tous les utilisateurs ayant un rôle spécifique
     * @param role rôle à rechercher
     * @return liste des utilisateurs
     */
    java.util.List<UserApp> findByRole(String role);

    /**
     * Compte le nombre d'utilisateurs par rôle
     * @param role rôle à compter
     * @return nombre d'utilisateurs
     */
    @Query("SELECT COUNT(u) FROM UserApp u WHERE u.role = :role")
    long countByRole(@Param("role") String role);

    /**
     * Trouve les utilisateurs créés après une certaine date
     * @param date date de référence
     * @return liste des utilisateurs
     */
    @Query("SELECT u FROM UserApp u WHERE u.createdAt >= :date")
    java.util.List<UserApp> findUsersCreatedAfter(@Param("date") java.time.LocalDateTime date);
}
