package com.example.demoSecurityJ2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application Spring Boot pour le TP 2b - Cookies
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@SpringBootApplication
public class MainTP2b {

    public static void main(String[] args) {
        SpringApplication.run(MainTP2b.class, args);

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║              TP 2b - SPRING SECURITY                    ║");
        System.out.println("║                    COOKIES                              ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.println("║  🌐 Application démarrée sur http://localhost:8080      ║");
        System.out.println("║  🍪 Endpoints disponibles :                             ║");
        System.out.println("║     • GET  /get-cookie                                  ║");
        System.out.println("║     • GET  /read-cookie                                 ║");
        System.out.println("║     • GET  /delete-cookie                               ║");
        System.out.println("║     • GET  /cookie-info                                 ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}