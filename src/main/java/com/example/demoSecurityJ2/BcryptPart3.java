package com.example.demoSecurityJ2;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptPart3 {

    public static void main(String[] args) {
        System.out.println("=== PARTIE 3 : BCrypt - Hash adaptatif ===\n");

        // Instanciation de l'encodeur BCrypt
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // Test avec différentes chaînes
        String[] testStrings = {"toto", "password", "Matthieu", "12345", "motDePasseComplexe!"};

        System.out.println("1. Hash de différentes chaînes :");
        System.out.println("" + "-".repeat(80));

        for (String str : testStrings) {
            String hash = encoder.encode(str);
            System.out.printf("%-20s -> %s%n", str, hash);
        }

        // Test spécifique avec "toto"
        System.out.println("\n2. Test de consistance avec 'toto' :");
        System.out.println("" + "-".repeat(50));

        String hash1 = encoder.encode("toto");
        String hash2 = encoder.encode("toto");

        System.out.println("Premier hash  : " + hash1);
        System.out.println("Deuxième hash : " + hash2);
        System.out.println("Hashes identiques ? " + hash1.equals(hash2));

        // Vérification avec matches()
        System.out.println("\n3. Vérification avec matches() :");
        System.out.println("" + "-".repeat(40));

        // Déclaration des variables comme demandé
        String totohaseh = encoder.encode("toto");
        String newotohaseh = encoder.encode("toto");

        System.out.println("totohaseh    : " + totohaseh);
        System.out.println("newotohaseh  : " + newotohaseh);

        // Tests de vérification
        boolean match1 = encoder.matches("toto", totohaseh);
        boolean match2 = encoder.matches("toto", newotohaseh);

        System.out.println();
        System.out.println("encoder.matches(\"toto\", totohaseh)    : " + match1);
        System.out.println("encoder.matches(\"toto\", newotohaseh)  : " + match2);

        // Tests supplémentaires pour bien comprendre
        System.out.println("\n4. Tests de sécurité :");
        System.out.println("" + "-".repeat(30));

        // Test avec mauvais mot de passe
        boolean wrongPassword = encoder.matches("wrong", totohaseh);
        System.out.println("encoder.matches(\"wrong\", totohaseh)   : " + wrongPassword);

        // Test avec mot de passe vide
        boolean emptyPassword = encoder.matches("", totohaseh);
        System.out.println("encoder.matches(\"\", totohaseh)        : " + emptyPassword);

        // Analyse de la structure du hash BCrypt
        System.out.println("\n5. Analyse de la structure BCrypt :");
        System.out.println("" + "-".repeat(40));

        String exampleHash = encoder.encode("exemple");
        System.out.println("Hash BCrypt : " + exampleHash);
        System.out.println("Structure   : $2a$[cost]$[salt][hash]");
        System.out.println("- $2a$      : Version BCrypt");
        System.out.println("- [cost]    : Facteur de coût (nombre d'itérations)");
        System.out.println("- [salt]    : Sel aléatoire (22 caractères)");
        System.out.println("- [hash]    : Hash final (31 caractères)");

        analyzerStructureBCrypt(exampleHash);

        System.out.println("\n💡 Pourquoi BCrypt est-il 'magique' ?");
        System.out.println("- Chaque hash contient son propre sel aléatoire");
        System.out.println("- Même mot de passe = hash différent à chaque fois");
        System.out.println("- La fonction matches() extrait le sel du hash pour vérifier");
        System.out.println("- Résistant aux attaques rainbow tables");
        System.out.println("- Coût adaptatif : augmente la sécurité avec le temps");
    }

    /**
     * Analyse la structure d'un hash BCrypt
     */
    private static void analyzerStructureBCrypt(String hash) {
        if (hash.length() >= 60 && hash.startsWith("$2")) {
            String[] parts = hash.split("\\$");
            if (parts.length >= 4) {
                System.out.println("\nDécomposition :");
                System.out.println("- Version : $" + parts[1] + "$");
                System.out.println("- Coût    : " + parts[2]);
                System.out.println("- Sel     : " + parts[3].substring(0, 22));
                System.out.println("- Hash    : " + parts[3].substring(22));
            }
        }
    }
}