package com.example.demoSecurityJ2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration Spring Security pour le TP 2b
 * Désactive l'authentification par défaut pour permettre l'accès libre aux endpoints
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configuration de la chaîne de sécurité
     * Permet l'accès libre à tous les endpoints pour le TP
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Désactiver CSRF pour simplifier les tests (uniquement pour le TP)
                .csrf(csrf -> csrf.disable())

                // Autoriser toutes les requêtes sans authentification
                .authorizeHttpRequests(authz -> authz
                        .anyRequest().permitAll()
                )

                // Pas de formulaire de login
                .formLogin(form -> form.disable())

                // Pas d'authentification HTTP Basic
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}