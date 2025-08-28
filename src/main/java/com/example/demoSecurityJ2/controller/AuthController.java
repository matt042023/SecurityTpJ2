package com.example.demoSecurityJ2.controller;

import com.example.demoSecurityJ2.model.UserApp;
import com.example.demoSecurityJ2.service.JwtAuthenticationService;
import com.example.demoSecurityJ2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur d'authentification pour la Partie 3 du TP 2c
 * Gestion complète avec base de données
 *
 * Endpoints selon l'énoncé :
 * - POST /register : Création d'utilisateur
 * - POST /authenticate : Authentification avec BDD
 * - GET /verify-jwt/{jwt} : Validation JWT
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtAuthenticationService jwtService;

    // ============================================================================
    // PARTIE 3 : AUTHENTIFICATION AVEC BASE DE DONNÉES
    // ============================================================================

    /**
     * Création d'un nouvel utilisateur en BDD
     * Partie 3 de l'énoncé
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody UserApp userApp) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Validation des données d'entrée
            if (userApp.getUsername() == null || userApp.getUsername().trim().isEmpty()) {
                response.put("error", "Nom d'utilisateur requis");
                return ResponseEntity.badRequest().body(response);
            }

            if (userApp.getPassword() == null || userApp.getPassword().trim().isEmpty()) {
                response.put("error", "Mot de passe requis");
                return ResponseEntity.badRequest().body(response);
            }

            // Créer l'utilisateur
            UserApp createdUser = userService.createUser(
                    userApp.getUsername(),
                    userApp.getPassword(),
                    userApp.getEmail()
            );

            response.put("message", "Utilisateur créé avec succès");
            response.put("username", createdUser.getUsername());
            response.put("id", createdUser.getId());
            response.put("created_at", createdUser.getCreatedAt());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("error", "Erreur lors de la création de l'utilisateur");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Authentification avec base de données et génération de token JWT
     * Le subject du JWT doit être le username selon l'énoncé
     */
    @PostMapping("/authenticate")
    public ResponseEntity<Map<String, Object>> authenticate(@RequestBody UserApp loginRequest) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Validation des données
            if (loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
                response.put("error", "Nom d'utilisateur et mot de passe requis");
                return ResponseEntity.badRequest().body(response);
            }

            // Authentification avec la base de données
            UserApp user = userService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());

            if (user == null) {
                response.put("error", "Identifiants invalides");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // Génération du token JWT avec subject = username
            String token = jwtService.generateTokenForUser(user.getUsername());

            response.put("message", "Authentification réussie");
            response.put("token", token);
            response.put("token_type", "Bearer");
            response.put("username", user.getUsername());
            response.put("user_id", user.getId());
            response.put("role", user.getRole());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", "Erreur lors de l'authentification");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Validation JWT selon l'énoncé - Partie 3
     * URL: GET /verify-jwt/{jwt}
     * Renvoie true ou false selon la conformité du JWT
     */
    @GetMapping("/verify-jwt/{jwt}")
    public ResponseEntity<Map<String, Object>> verifyJwt(@PathVariable String jwt) {
        Map<String, Object> response = new HashMap<>();

        boolean isValid = jwtService.validateToken(jwt);
        response.put("valid", isValid);
        response.put("jwt", jwt);

        if (isValid) {
            String username = jwtService.getUsernameFromToken(jwt);
            response.put("subject", username);

            // Vérifier si l'utilisateur existe toujours en base
            boolean userExists = userService.userExists(username);
            response.put("user_exists", userExists);

            if (userExists) {
                UserApp user = userService.findByUsername(username);
                response.put("user_info", Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "email", user.getEmail() != null ? user.getEmail() : "",
                        "role", user.getRole()
                ));
            }

            // Informations du token
            response.put("token_info", jwtService.getTokenInfo(jwt));
            response.put("expired", jwtService.isTokenExpired(jwt));

        } else {
            response.put("error", "Token JWT invalide");
        }

        return ResponseEntity.ok(response);
    }

    // ============================================================================
    // ENDPOINTS UTILITAIRES
    // ============================================================================

    /**
     * Obtenir des informations sur l'utilisateur connecté via token
     */
    @PostMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Extraire le token de l'header Authorization
            String token = authHeader.replace("Bearer ", "");

            if (!jwtService.validateToken(token)) {
                response.put("error", "Token invalide");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String username = jwtService.getUsernameFromToken(token);
            UserApp user = userService.findByUsername(username);

            if (user == null) {
                response.put("error", "Utilisateur non trouvé");
                return ResponseEntity.notFound().build();
            }

            response.put("user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "email", user.getEmail() != null ? user.getEmail() : "",
                    "role", user.getRole(),
                    "created_at", user.getCreatedAt()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", "Erreur lors de la récupération des informations utilisateur");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Endpoint pour obtenir la liste de tous les utilisateurs (admin seulement)
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Map<String, Object> response = new HashMap<>();

        // Vérification d'autorisation (optionnelle pour le TP)
        if (authHeader != null) {
            try {
                String token = authHeader.replace("Bearer ", "");
                if (jwtService.validateToken(token)) {
                    String username = jwtService.getUsernameFromToken(token);
                    UserApp currentUser = userService.findByUsername(username);

                    if (currentUser != null && !"ADMIN".equals(currentUser.getRole())) {
                        response.put("error", "Accès non autorisé - Rôle admin requis");
                        return ResponseEntity.status(403).body(response);
                    }
                }
            } catch (Exception e) {
                // Continuer sans autorisation pour le TP
            }
        }

        try {
            response.put("users", userService.getAllUsers().stream()
                    .map(user -> Map.of(
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "email", user.getEmail() != null ? user.getEmail() : "",
                            "role", user.getRole(),
                            "created_at", user.getCreatedAt()
                    ))
                    .toList());

            response.put("stats", userService.getUserStats());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", "Erreur lors de la récupération des utilisateurs");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Endpoint pour réinitialiser les utilisateurs de démonstration
     */
    @PostMapping("/init-demo-users")
    public ResponseEntity<Map<String, Object>> initDemoUsers() {
        Map<String, Object> response = new HashMap<>();

        try {
            userService.initializeDefaultUsers();

            response.put("message", "Utilisateurs de démonstration initialisés");
            response.put("users_created", Map.of(
                    "matthieu", "password123",
                    "admin", "admin123 (ADMIN)",
                    "user", "user123",
                    "diginamic", "formation2024"
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", "Erreur lors de l'initialisation des utilisateurs de démonstration");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Endpoint de test pour créer un utilisateur rapidement
     */
    @PostMapping("/create-test-user")
    public ResponseEntity<Map<String, Object>> createTestUser(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();

        try {
            boolean created = userService.createTestUser(username, password);

            if (created) {
                response.put("message", "Utilisateur de test créé avec succès");
                response.put("username", username);
            } else {
                response.put("message", "Utilisateur déjà existant");
                response.put("username", username);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", "Erreur lors de la création de l'utilisateur de test");
            return ResponseEntity.internalServerError().body(response);
        }
    }
}