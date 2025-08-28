package com.example.demoSecurityJ2;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Sha256Part1 {

    /**
     * Calcule le hash SHA-256 d'une chaîne de caractères
     * @param input la chaîne à hasher
     * @return le hash en format hexadécimal
     * @throws NoSuchAlgorithmException si l'algorithme SHA-256 n'est pas disponible
     */
    public static String getHash(String input) throws NoSuchAlgorithmException {
        // 1. Créer une instance de MessageDigest pour SHA-256
        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        // 2. Calculer le hash des bytes de la chaîne (UTF-8)
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

        // 3. Convertir le tableau de bytes en représentation hexadécimale
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            // Convertir chaque byte en hexadécimal sur 2 caractères
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }

    public static void main(String[] args) {
        // Liste des prénoms de votre cours (à adapter selon votre classe)
        String[] prenoms = {
                "Matthieu", "Tommy", "Nuno", "Sandrine", "Robin",
                "Cyril", "Laurence", "Dmitry", "Angeline", "Daris",
                "Julien", "Sarah"
        };

        System.out.println("=== PARTIE 1 : SHA-256 Hash des prénoms ===\n");

        for (String prenom : prenoms) {
            try {
                String hash = getHash(prenom);
                System.out.printf("%-10s -> %s%n", prenom, hash);
            } catch (NoSuchAlgorithmException e) {
                System.err.println("Erreur : algorithme SHA-256 non disponible - " + e.getMessage());
            }
        }

        // Démonstration : même entrée = même hash
        System.out.println("\n=== Vérification de la consistance ===");
        try {
            String hash1 = getHash("Matthieu");
            String hash2 = getHash("Matthieu");
            System.out.println("Hash 1 : " + hash1);
            System.out.println("Hash 2 : " + hash2);
            System.out.println("Identiques ? " + hash1.equals(hash2));
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
