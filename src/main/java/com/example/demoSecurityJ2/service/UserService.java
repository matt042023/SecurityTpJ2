package com.example.demoSecurityJ2.service;

import com.example.demoSecurityJ2.model.UserApp;
import com.example.demoSecurityJ2.repository.UserAppRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des utilisateurs - Partie 3 du TP
 * Gère la création, authentification et validation des utilisateurs
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@Service
public class UserService {

    @Autowired
    private UserAppRepository userRepository;

    @Autowired
    private JwtAuthenticationService jwtService;

    // ============================================================================
    // GESTION DES UTILISATEURS
    // ============================================================================

    /**
     * Crée un nouvel utilisateur avec mot de passe hashé
     * @param username nom d'utilisateur
     * @param password mot de passe en clair
     * @return UserApp créé ou null si erreur
     */
    public UserApp createUser(String username, String password) {
        return createUser(username, password, null);
    }

    /**
     * Crée un nouvel utilisateur avec email
     * @param username nom d'utilisateur
     * @param password mot de passe en clair
     * @param email email (optionnel)
     * @return UserApp créé ou null si erreur
     */
    public UserApp createUser(String username, String password, String email) {
        // Vérifications
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom d'utilisateur est requis");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe est requis");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Ce nom d'utilisateur existe déjà");
        }

        if (email != null && !email.trim().isEmpty() && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        // Création de l'utilisateur avec mot de passe hashé
        UserApp user = UserApp.createWithHashedPassword(username, password, email);

        return userRepository.save(user);
    }

    /**
     * Authentifie un utilisateur avec username/password
     * @param username nom d'utilisateur
     * @param password mot de passe en clair
     * @return UserApp si authentification réussie, null sinon
     */
    public UserApp authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        Optional<UserApp> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return null;
        }

        UserApp user = userOpt.get();
        if (user.checkPassword(password)) {
            return user;
        }

        return null;
    }

    /**
     * Génère un token JWT pour un utilisateur authentifié
     * @param username nom d'utilisateur
     * @param password mot de passe
     * @return token JWT ou null si authentification échoue
     */
    public String loginAndGenerateToken(String username, String password) {
        UserApp user = authenticate(username, password);
        if (user != null) {
            return jwtService.generateTokenForUser(user.getUsername());
        }
        return null;
    }

    // ============================================================================
    // MÉTHODES DE CONSULTATION
    // ============================================================================

    /**
     * Trouve un utilisateur par son nom d'utilisateur
     * @param username nom d'utilisateur
     * @return UserApp ou null
     */
    public UserApp findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    /**
     * Vérifie si un utilisateur existe
     * @param username nom d'utilisateur
     * @return true si existe, false sinon
     */
    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Obtient tous les utilisateurs
     * @return liste de tous les utilisateurs
     */
    public List<UserApp> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Compte le nombre total d'utilisateurs
     * @return nombre d'utilisateurs
     */
    public long getUserCount() {
        return userRepository.count();
    }

    /**
     * Obtient les statistiques des utilisateurs
     * @return map avec les statistiques
     */
    public java.util.Map<String, Object> getUserStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total_users", getUserCount());
        stats.put("admin_count", userRepository.countByRole("ADMIN"));
        stats.put("user_count", userRepository.countByRole("USER"));

        // Utilisateurs créés aujourd'hui
        java.time.LocalDateTime today = java.time.LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        stats.put("users_created_today", userRepository.findUsersCreatedAfter(today).size());

        return stats;
    }

    // ============================================================================
    // MÉTHODES D'INITIALISATION
    // ============================================================================

    /**
     * Initialise des utilisateurs par défaut si aucun n'existe
     */
    public void initializeDefaultUsers() {
        if (getUserCount() == 0) {
            System.out.println("Aucun utilisateur trouvé. Création des utilisateurs par défaut...");

            try {
                createUser("matthieu", "password123", "matthieu@diginamic.fr");
                createUser("admin", "admin123", "admin@diginamic.fr");
                createUser("user", "user123", "user@diginamic.fr");
                createUser("diginamic", "formation2024", "formation@diginamic.fr");

                // Définir admin comme ADMIN
                UserApp admin = findByUsername("admin");
                if (admin != null) {
                    admin.setRole("ADMIN");
                    userRepository.save(admin);
                }

                System.out.println("✅ Utilisateurs par défaut créés avec succès!");
                System.out.println("   - matthieu:password123");
                System.out.println("   - admin:admin123 (ADMIN)");
                System.out.println("   - user:user123");
                System.out.println("   - diginamic:formation2024");

            } catch (Exception e) {
                System.err.println("❌ Erreur lors de la création des utilisateurs par défaut: " + e.getMessage());
            }
        }
    }

    /**
     * Crée un utilisateur de test spécifique
     * @param username nom d'utilisateur
     * @param password mot de passe
     * @return succès ou échec
     */
    public boolean createTestUser(String username, String password) {
        try {
            if (!userExists(username)) {
                createUser(username, password);
                System.out.println("✅ Utilisateur de test créé: " + username);
                return true;
            } else {
                System.out.println("ℹ️ Utilisateur déjà existant: " + username);
                return false;
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur création utilisateur " + username + ": " + e.getMessage());
            return false;
        }
    }
}