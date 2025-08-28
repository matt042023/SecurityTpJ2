package com.example.demoSecurityJ2;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Sha256Part2 {

    /**
     * Calcule le hash SHA-256 d'une chaîne
     */
    public static String getHash(String input) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /**
     * Trouve le plus petit nonce pour qu'un hash commence par "0000"
     * @param prenom le prénom de base
     * @return le nonce trouvé
     */
    public static int findNonce(String prenom) {
        int nonce = 1;
        String target = "0000"; // 4 zéros en début de hash

        System.out.printf("Recherche du nonce pour '%s'...%n", prenom);

        while (true) {
            try {
                // Créer neoPrenom = prénom + nonce
                String neoPrenom = prenom + nonce;
                String hash = getHash(neoPrenom);

                // Afficher le progrès tous les 10000 essais
                if (nonce % 10000 == 0) {
                    System.out.printf("  Nonce %d : %s -> %s%n", nonce, neoPrenom, hash.substring(0, 8) + "...");
                }

                // Vérifier si le hash commence par "0000"
                if (hash.startsWith(target)) {
                    System.out.printf("✅ TROUVÉ ! Nonce %d : %s -> %s%n%n", nonce, neoPrenom, hash);
                    return nonce;
                }

                nonce++;

                // Sécurité : éviter les boucles infinies
                if (nonce > 1000000) {
                    System.out.printf("❌ Abandon après 1M d'essais pour '%s'%n%n", prenom);
                    return -1;
                }

            } catch (NoSuchAlgorithmException e) {
                System.err.println("Erreur lors du calcul du hash : " + e.getMessage());
                return -1;
            }
        }
    }

    public static void main(String[] args) {
        String[] prenoms = {
                "Matthieu", "Tommy", "Nuno", "Sandrine", "Robin"
        };

        System.out.println("=== PARTIE 2 : Proof of Work (Mining) ===");
        System.out.println("Objectif : trouver le plus petit nonce pour que hash(prénom + nonce) commence par '0000'\n");

        for (String prenom : prenoms) {
            long startTime = System.currentTimeMillis();
            int nonce = findNonce(prenom);
            long endTime = System.currentTimeMillis();

            if (nonce > 0) {
                System.out.printf("Prénom : %-10s | Nonce : %-6d | Temps : %d ms%n",
                        prenom, nonce, (endTime - startTime));

                // Vérification du résultat
                try {
                    String neoPrenom = prenom + nonce;
                    String finalHash = getHash(neoPrenom);
                    System.out.printf("Vérification : %s -> %s%n", neoPrenom, finalHash.substring(0, 10) + "...");
                } catch (NoSuchAlgorithmException e) {
                    System.err.println("Erreur de vérification : " + e.getMessage());
                }
            }
            System.out.println("" + "-".repeat(60));
        }

        System.out.println("\n💡 Explication du Proof of Work :");
        System.out.println("- Concept utilisé dans Bitcoin et autres cryptomonnaies");
        System.out.println("- Plus de zéros requis = plus de difficulté = plus de temps");
        System.out.println("- C'est ce qui sécurise la blockchain !");
    }
}