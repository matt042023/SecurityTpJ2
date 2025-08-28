package com.example.demoSecurityJ2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration Spring Security pour le TP 2c - JWT
 * Désactive l'authentification par défaut pour permettre l'accès libre aux endpoints du TP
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
                        .requestMatchers("/h2-console/**").permitAll()  // Console H2
                        .requestMatchers("/api/auth/**").permitAll()    // Endpoints d'authentification
                        .requestMatchers("/login").permitAll()         // Endpoint login partie 2
                        .requestMatchers("/create-jwt").permitAll()     // Endpoints JWT
                        .requestMatchers("/get-jwt").permitAll()
                        .requestMatchers("/verify-jwt/**").permitAll()
                        .requestMatchers("/create-custom-jwt").permitAll()
                        .requestMatchers("/token-info").permitAll()
                        .anyRequest().permitAll()  // Tout le reste autorisé pour le TP
                )

                // Pas de formulaire de login Spring Security
                .formLogin(form -> form.disable())

                // Pas d'authentification HTTP Basic
                .httpBasic(basic -> basic.disable())

                // Configuration pour la console H2
                .headers(headers -> headers.frameOptions().disable());

        return http.build();
    }
}