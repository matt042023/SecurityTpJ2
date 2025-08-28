package com.example.demoSecurityJ2.config;

import com.example.demoSecurityJ2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initialisation des données au démarrage de l'application
 * Crée les utilisateurs par défaut pour le TP
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("INITIALISATION DES DONNÉES DU TP");
        System.out.println("=".repeat(60));

        // Initialiser les utilisateurs par défaut
        userService.initializeDefaultUsers();

        // Afficher les statistiques
        var stats = userService.getUserStats();
        System.out.println("\n📊 Statistiques des utilisateurs :");
        stats.forEach((key, value) -> System.out.println("   " + key + " : " + value));

        System.out.println("\n🔗 URLs utiles :");
        System.out.println("   Console H2 : http://localhost:8080/h2-console");
        System.out.println("   JDBC URL   : jdbc:h2:mem:jwt_tp_db");
        System.out.println("   Username   : sa");
        System.out.println("   Password   : password");

        System.out.println("\n🧪 Tests recommandés :");
        System.out.println("   1. POST /api/auth/register (créer utilisateur)");
        System.out.println("   2. POST /api/auth/authenticate (obtenir token)");
        System.out.println("   3. GET /verify-jwt/{token} (valider token)");

        System.out.println("\n" + "=".repeat(60));
    }
}