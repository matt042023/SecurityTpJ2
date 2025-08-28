package com.example.demoSecurityJ2.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour la gestion des cookies dans le TP 2b
 *
 * Endpoints :
 * - GET /get-cookie : Créer et poser un cookie
 * - GET /read-cookie : Lire les cookies existants
 * - GET /delete-cookie : Supprimer un cookie
 * - GET /cookie-info : Informations sur les cookies
 *
 * @author Matthieu - Formation Java Spring Boot
 */
@RestController
@RequestMapping
public class CookieController {

    // ============================================================================
    // PARTIE 1 : CRÉATION ET POSE D'UN COOKIE (selon énoncé du TP)
    // ============================================================================

    /**
     * Endpoint principal du TP : /get-cookie
     * Crée un cookie et l'envoie au client
     *
     * @return ResponseEntity avec le cookie dans les headers
     */
    @GetMapping("/get-cookie")
    public ResponseEntity<String> getCookie() {

        // Configuration des valeurs du cookie (selon énoncé TP)
        String cookieName = "diginamic_session";
        String cookieValue = "matthieu_tp2b_" + System.currentTimeMillis();

        // Création du cookie avec ResponseCookie (selon énoncé TP)
        ResponseCookie tokenCookie = ResponseCookie.from(
                cookieName,
                cookieValue
        ).build();

        // Retour avec cookie dans le header (selon énoncé TP)
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        tokenCookie.toString()
                )
                .body("cookie posé avec succès");
    }

    // ============================================================================
    // EXTENSIONS PÉDAGOGIQUES : AUTRES FONCTIONNALITÉS COOKIES
    // ============================================================================

    /**
     * Version avancée avec options de sécurité
     */
    @GetMapping("/get-secure-cookie")
    public ResponseEntity<String> getSecureCookie() {

        String cookieName = "secure_token";
        String cookieValue = "secure_value_" + LocalDateTime.now();

        // Cookie avec options de sécurité avancées
        ResponseCookie secureCookie = ResponseCookie.from(cookieName, cookieValue)
                .httpOnly(true)           // Non accessible via JavaScript (sécurité XSS)
                .secure(false)            // HTTPS uniquement (false pour dev local)
                .sameSite("Strict")       // Protection CSRF
                .maxAge(Duration.ofHours(1))  // Expire dans 1 heure
                .path("/")                // Valide sur tout le site
                .domain("localhost")      // Domaine spécifique
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, secureCookie.toString())
                .body("Cookie sécurisé créé avec succès !\n" +
                        "Options : HttpOnly, SameSite=Strict, MaxAge=1h");
    }

    /**
     * Lecture de tous les cookies reçus
     */
    @GetMapping("/read-cookie")
    public ResponseEntity<Map<String, Object>> readCookies(HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();
        Cookie[] cookies = request.getCookies();

        if (cookies == null || cookies.length == 0) {
            response.put("message", "Aucun cookie trouvé");
            response.put("cookies", new HashMap<>());
            return ResponseEntity.ok(response);
        }

        Map<String, String> cookieMap = new HashMap<>();
        for (Cookie cookie : cookies) {
            cookieMap.put(cookie.getName(), cookie.getValue());
        }

        response.put("message", "Cookies trouvés : " + cookies.length);
        response.put("cookies", cookieMap);
        response.put("details", Arrays.stream(cookies)
                .map(this::getCookieDetails)
                .toArray());

        return ResponseEntity.ok(response);
    }

    /**
     * Suppression d'un cookie spécifique
     */
    @GetMapping("/delete-cookie")
    public ResponseEntity<String> deleteCookie(@RequestParam(defaultValue = "diginamic_session") String name) {

        // Pour supprimer un cookie, on le recrée avec MaxAge = 0
        ResponseCookie deleteCookie = ResponseCookie.from(name, "")
                .maxAge(0)
                .path("/")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .body("Cookie '" + name + "' supprimé avec succès");
    }

    /**
     * Informations générales sur les cookies
     */
    @GetMapping("/cookie-info")
    public ResponseEntity<Map<String, Object>> getCookieInfo(HttpServletRequest request) {

        Map<String, Object> info = new HashMap<>();

        // Informations générales
        info.put("server_time", LocalDateTime.now());
        info.put("user_agent", request.getHeader("User-Agent"));
        info.put("remote_addr", request.getRemoteAddr());

        // Analyse des cookies
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            info.put("cookie_count", cookies.length);
            info.put("cookie_names", Arrays.stream(cookies)
                    .map(Cookie::getName)
                    .toArray());
        } else {
            info.put("cookie_count", 0);
            info.put("cookie_names", new String[]{});
        }

        // Instructions de test
        Map<String, String> instructions = new HashMap<>();
        instructions.put("postman", "Utiliser l'onglet 'Cookies' pour voir les cookies");
        instructions.put("navigateur", "F12 > Application/Storage > Cookies");
        instructions.put("curl", "curl -c cookies.txt -b cookies.txt http://localhost:8080/get-cookie");
        info.put("test_instructions", instructions);

        return ResponseEntity.ok(info);
    }

    /**
     * Endpoint de test combiné - créer plusieurs cookies
     */
    @GetMapping("/test-multiple-cookies")
    public ResponseEntity<String> createMultipleCookies() {

        // Cookie de session
        ResponseCookie sessionCookie = ResponseCookie.from("session_id", "sess_" + System.currentTimeMillis())
                .maxAge(Duration.ofMinutes(30))
                .httpOnly(true)
                .build();

        // Cookie de préférences
        ResponseCookie prefCookie = ResponseCookie.from("user_pref", "theme=dark;lang=fr")
                .maxAge(Duration.ofDays(30))
                .build();

        // Cookie temporaire
        ResponseCookie tempCookie = ResponseCookie.from("temp_data", "test_value")
                .maxAge(Duration.ofMinutes(5))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, sessionCookie.toString())
                .header(HttpHeaders.SET_COOKIE, prefCookie.toString())
                .header(HttpHeaders.SET_COOKIE, tempCookie.toString())
                .body("3 cookies créés avec succès :\n" +
                        "- session_id (30min, HttpOnly)\n" +
                        "- user_pref (30 jours)\n" +
                        "- temp_data (5min)");
    }

    // ============================================================================
    // MÉTHODES UTILITAIRES
    // ============================================================================

    /**
     * Extrait les détails d'un cookie pour l'affichage
     */
    private Map<String, Object> getCookieDetails(Cookie cookie) {
        Map<String, Object> details = new HashMap<>();
        details.put("name", cookie.getName());
        details.put("value", cookie.getValue());
        details.put("domain", cookie.getDomain());
        details.put("path", cookie.getPath());
        details.put("maxAge", cookie.getMaxAge());
        details.put("secure", cookie.getSecure());
        details.put("httpOnly", cookie.isHttpOnly());
        return details;
    }
}