package com.example.demoSecurityJ2.controller;

import com.example.demoSecurityJ2.model.UserApp;
import com.example.demoSecurityJ2.service.JwtAuthenticationService;
import com.example.demoSecurityJ2.service.UserService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur JWT pour les parties 2 et 3 du TP 2c
 *
 * Endpoints selon l'énoncé :
 * - POST /login : Authentification
 * - GET /create-jwt : Création de token
 * - GET /get-jwt : Visualisation de token
 * - GET /verify-jwt/{jwt} : Validation de token
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@RestController
@RequestMapping
public class JwtController {

    @Autowired
    private JwtAuthenticationService jwtService;

    @Autowired
    private UserService userService;

    // ============================================================================
    // PARTIE 2 : ENDPOINTS BASIQUES JWT
    // ============================================================================

    /**
     * Endpoint /login selon l'énoncé du TP - Partie 2
     * Reçoit un objet UserApp (pour l'instant pas besoin d'être en BDD)
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody UserApp userApp) {
        Map<String, Object> response = new HashMap<>();

        System.out.println("Tentative de login pour : " + userApp.getUsername());

        // Pour la partie 2, authentification basique (sera améliorée en partie 3)
        if (userApp.getUsername() == null || userApp.getUsername().trim().isEmpty()) {
            response.put("error", "Nom d'utilisateur requis");
            return ResponseEntity.badRequest().body(response);
        }

        if (userApp.getPassword() == null || userApp.getPassword().trim().isEmpty()) {
            response.put("error", "Mot de passe requis");
            return ResponseEntity.badRequest().body(response);
        }

        // Authentification simple pour la partie 2 (sera remplacée par BDD en partie 3)
        boolean isValidUser = authenticateBasic(userApp.getUsername(), userApp.getPassword());

        if (!isValidUser) {
            response.put("error", "Identifiants invalides");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Génération du token JWT avec le subject = username
        String token = jwtService.generateTokenForUser(userApp.getUsername());

        response.put("message", "Authentification réussie");
        response.put("username", userApp.getUsername());
        response.put("token", token);
        response.put("token_type", "Bearer");

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint /create-jwt selon l'énoncé
     * Renvoie une String dont la valeur est generateToken()
     */
    @GetMapping("/create-jwt")
    public String createJwt() {
        return jwtService.generateToken();
    }

    /**
     * Endpoint /get-jwt selon l'énoncé
     * Visualise le JWT généré
     */
    @GetMapping("/get-jwt")
    public ResponseEntity<Map<String, Object>> getJwt() {
        String token = jwtService.generateToken();

        Map<String, Object> response = new HashMap<>();
        response.put("jwt", token);
        response.put("info", jwtService.getTokenInfo(token));
        response.put("valid", jwtService.validateToken(token));

        // Décomposition du token pour visualisation
        String[] parts = token.split("\\.");
        if (parts.length == 3) {
            response.put("header", new String(java.util.Base64.getUrlDecoder().decode(parts[0])));
            response.put("payload", new String(java.util.Base64.getUrlDecoder().decode(parts[1])));
            response.put("signature", parts[2]);
        }

        return ResponseEntity.ok(response);
    }

    // ============================================================================
    // PARTIE 3 : ENDPOINT DE VALIDATION
    // ============================================================================

    /**
     * Endpoint /verify-jwt/{jwt} selon l'énoncé - Partie 3
     * Renvoie true ou false selon la conformité du JWT
     */
    @GetMapping("/verify-jwt/{jwt}")
    public ResponseEntity<Map<String, Object>> verifyJwt(@PathVariable String jwt) {
        Map<String, Object> response = new HashMap<>();

        boolean isValid = jwtService.validateToken(jwt);
        response.put("valid", isValid);
        response.put("jwt", jwt);

        if (isValid) {
            // Si valide, ajouter les informations extraites
            String username = jwtService.getUsernameFromToken(jwt);
            Claims claims = jwtService.getClaimsFromToken(jwt);

            response.put("subject", username);
            response.put("issued_at", claims != null ? claims.getIssuedAt() : null);
            response.put("expiration", claims != null ? claims.getExpiration() : null);
            response.put("expired", jwtService.isTokenExpired(jwt));

            if (claims != null) {
                Map<String, Object> customClaims = new HashMap<>();
                claims.forEach((key, value) -> {
                    if (!"sub".equals(key) && !"iat".equals(key) && !"exp".equals(key)) {
                        customClaims.put(key, value);
                    }
                });
                response.put("custom_claims", customClaims);
            }
        } else {
            response.put("error", "Token invalide ou expiré");
        }

        return ResponseEntity.ok(response);
    }

    // ============================================================================
    // ENDPOINTS SUPPLÉMENTAIRES POUR LA DÉMONSTRATION
    // ============================================================================

    /**
     * Endpoint pour créer un JWT avec des claims personnalisés
     */
    @PostMapping("/create-custom-jwt")
    public ResponseEntity<Map<String, Object>> createCustomJwt(@RequestBody Map<String, Object> customClaims) {
        String username = (String) customClaims.getOrDefault("username", "user_demo");

        // Retirer username des claims pour éviter la duplication
        customClaims.remove("username");

        String token = jwtService.generateTokenWithClaims(username, customClaims);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("username", username);
        response.put("custom_claims", customClaims);
        response.put("info", jwtService.getTokenInfo(token));

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint pour obtenir des informations détaillées sur un token
     */
    @PostMapping("/token-info")
    public ResponseEntity<Map<String, Object>> getTokenInfo(@RequestBody Map<String, String> request) {
        String token = request.get("token");

        if (token == null || token.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Token requis"));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("valid", jwtService.validateToken(token));
        response.put("info", jwtService.getTokenInfo(token));

        return ResponseEntity.ok(response);
    }

    // ============================================================================
    // MÉTHODES UTILITAIRES
    // ============================================================================

    /**
     * Authentification basique pour la partie 2 (avant BDD)
     * Sera remplacée par la vérification en base de données
     */
    private boolean authenticateBasic(String username, String password) {
        // Pour la partie 2, authentification simple avec des utilisateurs prédéfinis
        Map<String, String> validUsers = Map.of(
                "matthieu", "password123",
                "admin", "admin123",
                "user", "user123",
                "diginamic", "formation2024"
        );

        return validUsers.containsKey(username) &&
                validUsers.get(username).equals(password);
    }
}