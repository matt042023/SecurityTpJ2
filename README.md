# TP 2c - Spring Security : JWT 🔐

**Formation Java Spring Boot - Diginamic**  
**Étudiant :** Matthieu  
**Sujet :** JSON Web Token (JWT) et authentification

## 🎯 Objectifs pédagogiques

Ce TP permet de comprendre et maîtriser :

- **Analyse et validation** de tokens JWT existants
- **Génération de tokens JWT** avec Spring Boot
- **Authentification stateless** avec JWT
- **Intégration base de données** avec JPA/Hibernate
- **Sécurisation d'API REST** avec tokens JWT

## 📋 Énoncé du TP

### Partie 1 : Compréhension JWT
- Projet Maven avec analyse de JWT existants
- Validation de tokens fournis dans l'énoncé
- Décodage d'un JWT "mystère"
- Test de clés secrètes suggérées

### Partie 2 : Endpoints JWT basiques
- Endpoint `/login` (POST) recevant un objet UserApp
- Service `JwtAuthenticationService`
- Endpoint `/create-jwt` retournant un token
- Endpoint `/get-jwt` pour visualiser le JWT

### Partie 3 : Authentification complète avec BDD
- Modèle `UserApp` en base de données
- Système de création d'utilisateurs
- Endpoint POST retournant un JWT si credentials valides
- Subject du JWT = username
- Endpoint GET `/verify-jwt/{jwt}` retournant true/false

## 🏗️ Architecture du projet

```
spring-security-tp2c/
├── pom.xml
├── src/main/java/com/diginamic/
│   ├── SpringSecurityJwtApplication.java     # Application principale
│   ├── jwt/
│   │   └── JwtPart1.java                     # Partie 1 : Analyse JWT
│   ├── model/
│   │   └── UserApp.java                      # Entité utilisateur
│   ├── repository/
│   │   └── UserAppRepository.java            # Repository JPA
│   ├── service/
│   │   ├── JwtAuthenticationService.java     # Service JWT
│   │   └── UserService.java                  # Service utilisateurs
│   ├── controller/
│   │   ├── JwtController.java                # Contrôleur Partie 2
│   │   └── AuthController.java               # Contrôleur Partie 3
│   └── config/
│       ├── SecurityConfig.java               # Configuration sécurité
│       └── DataInitializer.java              # Initialisation données
└── src/main/resources/
    └── application.properties                # Configuration
```

## 🚀 Installation et exécution

### Prérequis
- Java 21+
- Maven 3.8+
- Postman (pour les tests API)

### Démarrage rapide

```bash
# Cloner ou créer le projet
mkdir spring-security-tp2c
cd spring-security-tp2c

# Copier tous les fichiers du projet

# Compiler et lancer
mvn clean compile
mvn spring-boot:run
```

### Vérifications au démarrage
- ✅ Analyse JWT Partie 1 s'affiche en console
- ✅ Application démarre sur http://localhost:8080
- ✅ Utilisateurs par défaut créés automatiquement
- ✅ Console H2 accessible sur http://localhost:8080/h2-console

## 📡 API Endpoints

### 🔓 Partie 2 : JWT Basique

| Méthode | URL | Description |
|---------|-----|-------------|
| POST | `/login` | Authentification basique |
| GET | `/create-jwt` | Génération de token |
| GET | `/get-jwt` | Visualisation de token |

### 🔐 Partie 3 : JWT + Base de données

| Méthode | URL | Description |
|---------|-----|-------------|
| POST | `/api/auth/register` | Création utilisateur |
| POST | `/api/auth/authenticate` | Authentification avec BDD |
| GET | `/api/auth/verify-jwt/{jwt}` | Validation token |
| POST | `/api/auth/me` | Info utilisateur connecté |
| GET | `/api/auth/users` | Liste utilisateurs |

## 🧪 Tests rapides

### Test Partie 2 - Login basique

```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"matthieu","password":"password123"}'
```

### Test Partie 3 - Authentification BDD

```bash
# 1. Créer un utilisateur
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test123","email":"test@example.com"}'

# 2. S'authentifier
curl -X POST http://localhost:8080/api/auth/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test123"}'

# 3. Vérifier le token (remplacer TOKEN par le token reçu)
curl -X GET http://localhost:8080/api/auth/verify-jwt/TOKEN
```

## 🗄️ Base de données

### Configuration H2
- **URL :** `jdbc:h2:mem:jwt_tp_db`
- **Console :** http://localhost:8080/h2-console
- **Username :** `sa`
- **Password :** `password`

### Utilisateurs par défaut
| Username | Password | Rôle | Email |
|----------|----------|------|-------|
| matthieu | password123 | USER | matthieu@diginamic.fr |
| admin | admin123 | ADMIN | admin@diginamic.fr |
| user | user123 | USER | user@diginamic.fr |
| diginamic | formation2024 | USER | formation@diginamic.fr |

## 🔑 Concepts JWT expliqués

### Structure d'un JWT
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtYXR0aGlldSJ9.signature
[    HEADER    ].[     PAYLOAD     ].[SIGNATURE]
```

### Génération du token
```java
String jwt = Jwts.builder()
    .setSubject(username)           // Subject = nom utilisateur
    .setIssuedAt(new Date())        // Date d'émission
    .setExpiration(expiryDate)      // Date d'expiration
    .signWith(SignatureAlgorithm.HS256, secret.getBytes())
    .compact();
```

### Validation du token
```java
Claims claims = Jwts.parser()
    .setSigningKey(secret.getBytes())
    .parseClaimsJws(token)
    .getBody();
```

## 🛡️ Sécurité

### Bonnes pratiques implémentées
- ✅ **Mots de passe hashés** avec BCrypt
- ✅ **Tokens signés** avec HMAC-SHA256
- ✅ **Expiration des tokens** (24h par défaut)
- ✅ **Validation des entrées** utilisateur
- ✅ **Séparation des responsabilités** (Service/Controller)

### Points d'amélioration pour la production
- 🔧 Clé secrète dans variables d'environnement
- 🔧 Refresh tokens pour prolonger les sessions
- 🔧 Blacklist des tokens révoqués
- 🔧 Rate limiting sur les endpoints d'authentification
- 🔧 HTTPS obligatoire en production

## 📊 Réponses aux questions de l'énoncé

### Partie 1 : JWT Mystère

**JWT à analyser :**
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJKZSBuZSBzYWlzIHBhcyIsIm1lc3NhZ2UiOiLDoCBtb2lgbcOqbWUiLCJtZXNzYWdlLWNhY2jDqSI6InRyYXZhaWxsZSwgw6dhIGZpbml0IHRvdWpvdXJzIHBhciBwYXllciIsImxodW1vdXIiOiJjJ2VzdCBpbXBvcnRhbnQiLCJpYXQiOjE3NDQ4MzE5MTV9.wdaFguIzdkNKgVaYmSg5jHgYCDenuf