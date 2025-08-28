# 🧪 Guide de Test - TP 2c JWT

## 🚀 Démarrage de l'application

1. **Compiler et lancer**
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

2. **Vérifier le démarrage**
   - Console affiche l'analyse JWT de la partie 1
   - Application accessible sur `http://localhost:8080`
   - Utilisateurs par défaut créés automatiquement

## 🔐 Tests par partie

### Partie 1 : Analyse JWT (Maven seulement)

#### Exécution directe
```bash
mvn exec:java -Dexec.mainClass="com.diginamic.jwt.JwtPart1"
```

**Résultats attendus :**
- Analyse des JWT fournis dans l'énoncé
- Décodage du JWT mystère
- Test des clés secrètes suggérées

### Partie 2 : Endpoints basiques JWT

#### Test 1 : Endpoint /login (POST)

**Avec Postman :**
```json
POST http://localhost:8080/login
Content-Type: application/json

{
  "username": "matthieu",
  "password": "password123"
}
```

**Réponse attendue :**
```json
{
  "message": "Authentification réussie",
  "username": "matthieu",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "token_type": "Bearer"
}
```

#### Test 2 : Endpoint /create-jwt (GET)

**Requête :**
```
GET http://localhost:8080/create-jwt
```

**Réponse :** Token JWT simple (String)

#### Test 3 : Endpoint /get-jwt (GET)

**Requête :**
```
GET http://localhost:8080/get-jwt
```

**Réponse attendue :**
```json
{
  "jwt": "eyJhbGciOiJIUzI1NiJ9...",
  "info": "Subject: utilisateur_exemple...",
  "valid": true,
  "header": "{\"alg\":\"HS256\"}",
  "payload": "{\"sub\":\"utilisateur_exemple\",...}",
  "signature": "..."
}
```

### Partie 3 : Authentification avec BDD

#### Test 1 : Création d'utilisateur

**Requête :**
```json
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "nouveauuser",
  "password": "monpassword",
  "email": "user@example.com"
}
```

#### Test 2 : Authentification avec BDD

**Requête :**
```json
POST http://localhost:8080/api/auth/authenticate
Content-Type: application/json

{
  "username": "matthieu",
  "password": "password123"
}
```

**Réponse attendue :**
```json
{
  "message": "Authentification réussie",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "token_type": "Bearer",
  "username": "matthieu",
  "user_id": 1,
  "role": "USER"
}
```

#### Test 3 : Validation JWT avec pathvariable

**Requête :**
```
GET http://localhost:8080/api/auth/verify-jwt/eyJhbGciOiJIUzI1NiJ9...
```

**Réponse attendue :**
```json
{
  "valid": true,
  "jwt": "eyJhbGciOiJIUzI1NiJ9...",
  "subject": "matthieu",
  "user_exists": true,
  "user_info": {
    "id": 1,
    "username": "matthieu",
    "email": "matthieu@diginamic.fr",
    "role": "USER"
  },
  "expired": false
}
```

## 🗄️ Tests avec base de données H2

### Accès à la console H2
1. **URL :** `http://localhost:8080/h2-console`
2. **JDBC URL :** `jdbc:h2:mem:jwt_tp_db`
3. **Username :** `sa`
4. **Password :** `password`

### Requêtes SQL utiles
```sql
-- Voir tous les utilisateurs
SELECT * FROM user_app;

-- Voir les utilisateurs créés aujourd'hui
SELECT username, created_at FROM user_app 
WHERE DATE(created_at) = CURRENT_DATE;

-- Compter par rôle
SELECT role, COUNT(*) as count 
FROM user_app GROUP BY role;
```

## 📨 Collection Postman complète

### Variables d'environnement
- `baseUrl`: `http://localhost:8080`
- `token`: (à remplir après login)

### Requêtes organisées

#### Dossier "Partie 1 - JWT Analyse"
- Pas d'endpoints REST (exécution Maven)

#### Dossier "Partie 2 - JWT Basique"
1. **Login basique**
   - POST `{{baseUrl}}/login`
2. **Créer JWT**
   - GET `{{baseUrl}}/create-jwt`
3. **Visualiser JWT**
   - GET `{{baseUrl}}/get-jwt`

#### Dossier "Partie 3 - JWT + BDD"
1. **S'inscrire**
   - POST `{{baseUrl}}/api/auth/register`
2. **S'authentifier**
   - POST `{{baseUrl}}/api/auth/authenticate`
3. **Vérifier JWT**
   - GET `{{baseUrl}}/api/auth/verify-jwt/{{token}}`
4. **Info utilisateur**
   - POST `{{baseUrl}}/api/auth/me`
   - Header: `Authorization: Bearer {{token}}`

#### Dossier "Utilitaires"
1. **Lister utilisateurs**
   - GET `{{baseUrl}}/api/auth/users`
2. **Initialiser utilisateurs démo**
   - POST `{{baseUrl}}/api/auth/init-demo-users`
3. **Créer utilisateur test**
   - POST `{{baseUrl}}/api/auth/create-test-user?username=test&password=test123`

## ✅ Checklist de validation

### Partie 1
- [ ] Application Maven compile et s'exécute
- [ ] Analyse des JWT fournis affichée
- [ ] JWT mystère décodé correctement
- [ ] Clés secrètes testées

### Partie 2
- [ ] Endpoint `/login` fonctionne avec utilisateurs prédéfinis
- [ ] Endpoint `/create-jwt` retourne un token
- [ ] Endpoint `/get-jwt` affiche les détails du token
- [ ] Token JWT contient le bon subject

### Partie 3
- [ ] Endpoint `/register` crée des utilisateurs en BDD
- [ ] Endpoint `/authenticate` vérifie les mots de passe hashés
- [ ] JWT généré avec subject = username
- [ ] Endpoint `/verify-jwt/{jwt}` valide correctement
- [ ] Console H2 accessible et données visibles

## 🔧 Résolution de problèmes

### Erreurs courantes

#### "Table USER_APP not found"
```bash
# Redémarrer l'application pour recréer les tables
mvn spring-boot:run
```

#### "JWT malformed"
- Vérifier que le token est complet (header.payload.signature)
- Pas d'espaces ou caractères supplémentaires

#### "401 Unauthorized"
- Vérifier username/password
- Vérifier que l'utilisateur existe en BDD

#### Console H2 inaccessible
- Vérifier `spring.h2.console.enabled=true`
- URL exacte : `http://localhost:8080/h2-console`

## 🎯 Résultats attendus par question

### Questions de l'énoncé - Partie 1

**JWT mystère :**
```
Subject: "Je ne sais pas"
Messages: "à moi même", "travaille, ça finit toujours par payer"
Humour: "c'est important"
```

**Clés secrètes :**
- `essayeDoncCetteChouetteCleSecreteOnVerraSiCaMarche` : ❌
- `maToutAutantChouetteCleSecreteQueJeChoisiCommeJeVeux` : ❌
- (La vraie clé doit être trouvée par analyse/force brute)

---

**Bon test ! 🔐 Les JWT n'auront plus de secrets pour toi !**