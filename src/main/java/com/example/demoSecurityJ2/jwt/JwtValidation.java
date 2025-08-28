package com.example.demoSecurityJ2.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;

/**
 * Partie 1 du TP 2c - Compréhension et validation JWT
 *
 * @author Matthieu - Formation Java Spring Boot
 */
public class JwtValidation {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║              TP 2c - SPRING SECURITY                    ║");
        System.out.println("║                      JWT                                ║");
        System.out.println("║                   PARTIE 1                             ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();

        // Code de l'énoncé (légèrement modifié pour la démo)
        demonstrationJWT();

        // Tests des JWT fournis dans l'énoncé
        System.out.println("\n" + "=".repeat(60));
        System.out.println("VALIDATION DES JWT FOURNIS DANS L'ÉNONCÉ");
        System.out.println("=".repeat(60));

        // JWT à valider selon l'énoncé
        String[] jwtsToValidate = {
                "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJleGVtcGxlIiwibWVzc2FnZSI6IlZvaWNpIHVuZSBjaGHDrm5lIMOgIHNpZ25lciIsImlhdCI6MTc0NDgzMTMxNX0.VIBNB1C1j93PUDrbmFJwbJXXbTYNPwEGJbkEQHVZoYg",
                "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJleGVtcGxlIiwibWVzc2FnZSI6IlZvaWNpIHVuZSBjaGHDrm5lIMOgIHNpZ25lciIsImlhdCI6MTc0NDgzMTYwNn0.UZ6IO0Wvrnd4NP63diYjyvkNFNWI1NfDGP9lpfJyJSE",
                "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJleGVtcGxlIiwibWVzc2FnZSI6IlZvaWNpIHVuZSBjaGHDrm5lIMOgIHRpZ25lciIsImlhdCI6MTc0NDgzMTY0NX0.5vpcu1T7DmXDuoCBLhBJAQGE3HpNUO41-Tr0rkGrDY0",
                "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJleGVtcGxlIiwibWVzc2FnZSI6IlZvaWNpIHVuZSBjaGHDrm5lIMOgIHNpZ25lciIsImlhdCI6MTc0NDgzMTY3OH0.NXvOGwyMKQ9tK2z5dR6ER5tbf2plLlkxgJnCQ0lI13g"
        };

        for (int i = 0; i < jwtsToValidate.length; i++) {
            System.out.printf("JWT %d : %s%n", i + 1, validateJwtFromEnonce(jwtsToValidate[i]));
        }

        // Analyse du JWT mystère de l'énoncé
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ANALYSE DU JWT MYSTÈRE");
        System.out.println("=".repeat(60));

        String mysteryJwt = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJKZSBuZSBzYWlzIHBhcyIsIm1lc3NhZ2UiOiLDoCBtb2lgbcOqbWUiLCJtZXNzYWdlLWNhY2jDqSI6InRyYXZhaWxsZSwgw6dhIGZpbml0IHRvdWpvdXJzIHBhciBwYXllciIsImxodW1vdXIiOiJjJ2VzdCBpbXBvcnRhbnQiLCJpYXQiOjE3NDQ4MzE5MTV9.wdaFguIzdkNKgVaYmSg5jHgYCDenufwjlJEL7T42fLA";

        analyzeMysteryJwt(mysteryJwt);

        // Test des clés secrètes suggérées
        testSecretKeys(mysteryJwt);
    }

    /**
     * Méthode de démonstration selon l'énoncé du TP (légèrement adaptée)
     */
    public static void demonstrationJWT() {
        String secretKey = "maSuperCleSecrete123maSuperCleSecrete123";
        String message = "Voici une chaine a signer";

        // Génération d'un JWT avec payload = message
        String jwt = Jwts.builder()
                .setSubject("exemple")
                .claim("message", message)
                .setIssuedAt(new Date())
                .signWith(SignatureAlgorithm.HS256, secretKey.getBytes())
                .compact();

        System.out.println("JWT généré : " + jwt);

        // Décodage / vérification du JWT
        Claims claims = Jwts.parser()
                .setSigningKey(secretKey.getBytes())
                .parseClaimsJws(jwt)
                .getBody();

        System.out.println("Message extrait du JWT : " + claims.get("message"));
        System.out.println("Subject : " + claims.getSubject());
        System.out.println("Issued At : " + claims.getIssuedAt());
    }

    /**
     * Valide un JWT avec différentes clés possibles
     */
    public static String validateJwtFromEnonce(String jwt) {
        String[] possibleKeys = {
                "maSuperCleSecrete123maSuperCleSecrete123",
                "secretKey123",
                "diginamic2024"
        };

        for (String key : possibleKeys) {
            try {
                Claims claims = Jwts.parser()
                        .setSigningKey(key.getBytes())
                        .parseClaimsJws(jwt)
                        .getBody();

                return "✅ VALIDE avec clé '" + key + "' - Subject: " + claims.getSubject();
            } catch (Exception e) {
                // Continue avec la prochaine clé
            }
        }

        return "❌ INVALIDE avec toutes les clés testées";
    }

    /**
     * Analyse complète du JWT mystère de l'énoncé
     */
    public static void analyzeMysteryJwt(String jwt) {
        System.out.println("JWT mystère à analyser :");
        System.out.println(jwt);
        System.out.println();

        // Décoder sans vérification pour voir le contenu
        try {
            // Séparer les parties du JWT
            String[] parts = jwt.split("\\.");
            if (parts.length != 3) {
                System.out.println("❌ Format JWT invalide");
                return;
            }

            // Décoder le header (partie 1)
            String header = new String(java.util.Base64.getUrlDecoder().decode(parts[0]));
            System.out.println("Header : " + header);

            // Décoder le payload (partie 2)
            String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
            System.out.println("Payload : " + payload);

            // Essayer de parser le payload comme JSON pour extraire les informations
            // Pour simplifier, on va juste afficher le contenu brut
            System.out.println("\n🔍 Analyse du contenu :");

            if (payload.contains("\"sub\"")) {
                String subject = extractJsonValue(payload, "sub");
                System.out.println("Subject : " + subject);
            }

            if (payload.contains("\"message\"")) {
                String message = extractJsonValue(payload, "message");
                System.out.println("Message : " + message);
            }

            // Rechercher d'autres champs
            if (payload.contains("\"message-cache\"")) {
                String messageCache = extractJsonValue(payload, "message-cache");
                System.out.println("Message caché : " + messageCache);
            }

            if (payload.contains("\"lhumour\"")) {
                String humour = extractJsonValue(payload, "lhumour");
                System.out.println("Humour : " + humour);
            }

        } catch (Exception e) {
            System.out.println("❌ Erreur lors du décodage : " + e.getMessage());
        }
    }

    /**
     * Test des clés secrètes suggérées dans l'énoncé
     */
    public static void testSecretKeys(String jwt) {
        System.out.println("\n🔑 Test des clés secrètes suggérées :");

        String[] secretKeys = {
                "essayeDoncCetteChouetteCleSecreteOnVerraSiCaMarche",
                "maToutAutantChouetteCleSecreteQueJeChoisiCommeJeVeux"
        };

        for (String secretKey : secretKeys) {
            System.out.println("\nTest avec clé : " + secretKey);

            try {
                Claims claims = Jwts.parser()
                        .setSigningKey(secretKey.getBytes())
                        .parseClaimsJws(jwt)
                        .getBody();

                System.out.println("✅ SUCCÈS ! Cette clé fonctionne !");
                System.out.println("Subject : " + claims.getSubject());

                // Afficher tous les claims
                claims.forEach((key, value) -> {
                    if (!"iat".equals(key)) { // Ignorer issued at pour plus de lisibilité
                        System.out.println(key + " : " + value);
                    }
                });

                return; // Arrêter dès qu'on trouve la bonne clé

            } catch (Exception e) {
                System.out.println("❌ Cette clé ne fonctionne pas");
            }
        }

        System.out.println("\n❌ Aucune des clés suggérées ne fonctionne");
    }

    /**
     * Méthode utilitaire pour extraire une valeur JSON simple
     */
    private static String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":\"";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) return "Non trouvé";

        startIndex += searchKey.length();
        int endIndex = json.indexOf("\"", startIndex);
        if (endIndex == -1) return "Erreur parsing";

        return json.substring(startIndex, endIndex);
    }
}