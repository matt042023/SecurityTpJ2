package com.example.demoSecurityJ2.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service JWT pour l'authentification
 * Selon l'énoncé du TP 2c - Partie 2
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@Service
public class JwtAuthenticationService {
    // Clé secrète pour signer les JWT (en production, utiliser une clé plus sécurisée)
    private final String secret = "monSecretJwtDiginamicFormationMatthieu2024CleTresTresSecrete";

    // Durée de validité du token (24 heures)
    private final long jwtExpiration = 86400000; // 24h en millisecondes

    /**
     * Génère un token JWT pour un utilisateur
     * Méthode principale selon l'énoncé
     */
    public String generateToken() {
        return generateTokenForUser("utilisateur_exemple");
    }

    /**
     * Génère un token JWT pour un utilisateur spécifique
     * @param username nom d'utilisateur (sera le subject du JWT)
     * @return token JWT
     */
    public String generateTokenForUser(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .setSubject(username)                           // Subject = nom d'utilisateur
                .setIssuedAt(now)                              // Date d'émission
                .setExpiration(expiryDate)                     // Date d'expiration
                .claim("type", "access_token")                 // Type de token
                .claim("issuer", "diginamic_tp_matthieu")      // Émetteur
                .signWith(SignatureAlgorithm.HS256, secret.getBytes()) // Signature
                .compact();
    }

    /**
     * Génère un token JWT avec des claims personnalisés
     * @param username nom d'utilisateur
     * @param customClaims claims supplémentaires
     * @return token JWT
     */
    public String generateTokenWithClaims(String username, java.util.Map<String, Object> customClaims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        var builder = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .claim("type", "access_token")
                .claim("issuer", "diginamic_tp_matthieu");

        // Ajouter les claims personnalisés
        if (customClaims != null) {
            customClaims.forEach(builder::claim);
        }

        return builder.signWith(SignatureAlgorithm.HS256, secret.getBytes()).compact();
    }

    /**
     * Valide un token JWT et retourne true/false
     * @param token token à valider
     * @return true si valide, false sinon
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(secret.getBytes())
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            System.err.println("Token invalide : " + e.getMessage());
            return false;
        }
    }

    /**
     * Extrait le nom d'utilisateur (subject) d'un token JWT
     * @param token token JWT
     * @return nom d'utilisateur ou null si invalide
     */
    public String getUsernameFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secret.getBytes())
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (Exception e) {
            System.err.println("Impossible d'extraire le username : " + e.getMessage());
            return null;
        }
    }

    /**
     * Extrait tous les claims d'un token JWT
     * @param token token JWT
     * @return claims ou null si invalide
     */
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret.getBytes())
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            System.err.println("Impossible d'extraire les claims : " + e.getMessage());
            return null;
        }
    }

    /**
     * Vérifie si un token est expiré
     * @param token token JWT
     * @return true si expiré, false sinon
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) return true;

            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Obtient les informations détaillées d'un token
     * @param token token JWT
     * @return informations du token
     */
    public String getTokenInfo(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return "Token invalide";
            }

            StringBuilder info = new StringBuilder();
            info.append("Subject: ").append(claims.getSubject()).append("\n");
            info.append("Émis le: ").append(claims.getIssuedAt()).append("\n");
            info.append("Expire le: ").append(claims.getExpiration()).append("\n");
            info.append("Expiré: ").append(isTokenExpired(token) ? "Oui" : "Non").append("\n");

            // Ajouter les claims personnalisés
            claims.forEach((key, value) -> {
                if (!"sub".equals(key) && !"iat".equals(key) && !"exp".equals(key)) {
                    info.append(key).append(": ").append(value).append("\n");
                }
            });

            return info.toString();
        } catch (Exception e) {
            return "Erreur lors de l'analyse du token: " + e.getMessage();
        }
    }
}
