package com.example.demoSecurityJ2;

import com.example.demoSecurityJ2.jwt.JwtValidation;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application Spring Boot pour le TP 2c - JWT
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@SpringBootApplication
public class SpringSecurityJwtApplication {
    public static void main(String[] args) {
        // Exécuter d'abord la partie 1 (analyse JWT)
        System.out.println("Exécution de la Partie 1 - Analyse JWT...\n");
        JwtValidation.main(new String[]{});

        System.out.println("\n" + "=".repeat(80));
        System.out.println("DÉMARRAGE DE L'APPLICATION SPRING BOOT");
        System.out.println("=".repeat(80));

        // Démarrer l'application Spring Boot
        SpringApplication.run(SpringSecurityJwtApplication.class, args);

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║              TP 2c - JWT SPRING BOOT                    ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.println("║  🌐 Application démarrée sur http://localhost:8080      ║");
        System.out.println("║  🔐 Endpoints JWT disponibles :                         ║");
        System.out.println("║     • POST /login                                       ║");
        System.out.println("║     • GET  /create-jwt                                  ║");
        System.out.println("║     • GET  /get-jwt                                     ║");
        System.out.println("║     • GET  /verify-jwt/{jwt}                            ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}
