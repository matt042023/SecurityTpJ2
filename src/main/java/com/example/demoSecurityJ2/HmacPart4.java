package com.example.demoSecurityJ2;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class HmacPart4 {

    /**
     * Calcule le HMAC-SHA256 d'un message avec une clé secrète
     * @param message le message à signer
     * @param secretKey la clé secrète
     * @return le HMAC en Base64
     */
    public static String calculateHMAC(String message, String secretKey) {
        try {
            // Créer la clé
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    secretKey.getBytes(), "HmacSHA256"
            );

            // Initialiser le HMAC
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKeySpec);

            // Calculer le HMAC
            byte[] hmacBytes = mac.doFinal(message.getBytes());

            // Encoder en Base64 ou Hex
            return Base64.getEncoder().encodeToString(hmacBytes);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du calcul HMAC : " + e.getMessage(), e);
        }
    }

    /**
     * Trouve la clé secrète qui produit le hash attendu
     * @param message le message à hasher
     * @param expectedHash le hash attendu
     * @return la clé trouvée ou null
     */
    public static String findSecretKey(String message, String expectedHash) {
        System.out.println("Recherche de la clé secrète...");
        System.out.println("Message : " + message);
        System.out.println("Hash attendu : " + expectedHash);
        System.out.println();

        // Test avec des clés numériques de différentes longueurs
        for (int length = 1; length <= 10; length++) {
            System.out.printf("Test avec clés de %d chiffre(s)...%n", length);

            String key = findKeyOfLength(message, expectedHash, length);
            if (key != null) {
                return key;
            }
        }

        return null;
    }

    /**
     * Trouve une clé numérique de longueur donnée
     */
    private static String findKeyOfLength(String message, String expectedHash, int length) {
        // Calcul du nombre max d'itérations (10^length)
        int maxIterations = (int) Math.pow(10, length);

        for (int i = 0; i < maxIterations; i++) {
            // Créer une clé avec des zéros de padding
            String key = String.format("%0" + length + "d", i);

            try {
                String calculatedHash = calculateHMAC(message, key);

                // Afficher le progrès tous les 1000 essais (ou moins si peu d'itérations)
                if (i % Math.max(1000, maxIterations / 10) == 0 || i == maxIterations - 1) {
                    System.out.printf("  Clé %s : %s%n", key, calculatedHash.substring(0, 20) + "...");
                }

                if (calculatedHash.equals(expectedHash)) {
                    System.out.printf("✅ CLÉ TROUVÉE ! %s -> %s%n%n", key, calculatedHash);
                    return key;
                }

            } catch (Exception e) {
                System.err.printf("Erreur avec la clé %s : %s%n", key, e.getMessage());
            }
        }

        return null;
    }

    public static void main(String[] args) {
        System.out.println("=== PARTIE 4 : HMAC-SHA256 ===\n");

        // Test avec clé d'exemple
        String secretKey = "maCleSecrete";
        String message = "Voici une chaîne à signer";

        System.out.println("1. Exemple de calcul HMAC :");
        System.out.println("" + "-".repeat(35));
        System.out.println("Clé secrète : " + secretKey);
        System.out.println("Message     : " + message);

        String hmac = calculateHMAC(message, secretKey);
        System.out.println("HMAC        : " + hmac);

        // Hash des prénoms avec différentes clés
        System.out.println("\n2. HMAC des prénoms avec clé personnalisée :");
        System.out.println("" + "-".repeat(50));

        String[] prenoms = {"Matthieu", "Pierre", "Marie", "Jean", "Sophie"};
        String personalKey = "123456"; // Exemple de clé numérique

        for (String prenom : prenoms) {
            String prenomHmac = calculateHMAC(prenom, personalKey);
            System.out.printf("%-10s (clé: %s) -> %s%n", prenom, personalKey, prenomHmac);
        }

        // Recherche de la clé secrète pour le défi
        System.out.println("\n3. Défi : Recherche de la clé secrète :");
        System.out.println("" + "-".repeat(45));

        String targetMessage = "Diginamic c'est chouette";
        String targetHash = "rFmL9AfdBKWnjSnRAxF/vLMvZXk1S+zUR21tjzVXrkA=";

        String foundKey = findSecretKey(targetMessage, targetHash);

        if (foundKey != null) {
            System.out.printf("🎉 SUCCÈS ! La clé secrète est : %s%n", foundKey);

            // Vérification
            String verificationHash = calculateHMAC(targetMessage, foundKey);
            System.out.printf("Vérification : %s%n", verificationHash);
            System.out.printf("Attendu      : %s%n", targetHash);
            System.out.printf("Correspondent ? %s%n", verificationHash.equals(targetHash));
        } else {
            System.out.println("❌ Clé secrète non trouvée dans la plage testée");
            System.out.println("💡 Essayez d'élargir la recherche ou vérifiez le hash attendu");
        }

        System.out.println("\n💡 À propos de HMAC :");
        System.out.println("- Hash-based Message Authentication Code");
        System.out.println("- Garantit l'intégrité ET l'authenticité du message");
        System.out.println("- Utilisé dans JWT, API signatures, etc.");
        System.out.println("- Résistant aux attaques par extension de longueur");
    }
}