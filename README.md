# TP 2a - Spring Security : Hashage

**Formation Java Spring Boot - Diginamic**  
**Étudiant :** Matthieu  
**Sujet :** Hashage et sécurité cryptographique

## 🎯 Objectifs pédagogiques

Ce TP vous permet de comprendre et maîtriser :

- **SHA-256** : Fonction de hash cryptographique standard
- **Proof of Work** : Mécanisme de consensus blockchain
- **BCrypt** : Hash adaptatif pour mots de passe
- **HMAC-SHA256** : Hash authentifié avec clé secrète

## 🏗️ Structure du projet

```
spring-security-tp2a/
├── pom.xml
├── src/main/java/com/diginamic/security/
│   ├── MainTP2a.java           # Orchestrateur principal
│   ├── Sha256Part1.java        # Partie 1 : SHA-256 simple
│   ├── Sha256Part2.java        # Partie 2 : Proof of Work
│   ├── BcryptPart3.java        # Partie 3 : BCrypt
│   └── HmacPart4.java          # Partie 4 : HMAC-SHA256
└── README.md
```

## 🚀 Installation et exécution

### Prérequis

- Java 17+
- Maven 3.8+
- IDE (IntelliJ IDEA recommandé)

### Étapes d'installation

1. **Créer le projet Maven**
   ```bash
   mkdir spring-security-tp2a
   cd spring-security-tp2a
   ```

2. **Copier le pom.xml** (voir artifact pom_xml)

3. **Créer l'arborescence des packages**
   ```bash
   mkdir -p src/main/java/com/diginamic/security
   ```

4. **Copier les classes Java** dans le package `com.diginamic.security`

5. **Compiler le projet**
   ```bash
   mvn clean compile
   ```

### Exécution

#### Option 1 : Exécution via Maven

```bash
# Classe principale avec menu interactif
mvn exec:java -Dexec.mainClass="com.diginamic.security.MainTP2a"

# Ou exécuter une partie spécifique
mvn exec:java -Dexec.mainClass="com.diginamic.security.Sha256Part1"
mvn exec:java -Dexec.mainClass="com.diginamic.security.Sha256Part2"  
mvn exec:java -Dexec.mainClass="com.diginamic.security.BcryptPart3"
mvn exec:java -Dexec.mainClass="com.diginamic.security.HmacPart4"
```

#### Option 2 : Exécution via IDE

1. Ouvrir le projet dans votre IDE
2. Exécuter `MainTP2a.main()` pour le menu interactif
3. Ou exécuter directement chaque partie individuellement

## 📚 Détail des parties

### Partie 1 : SHA-256 Hash simple

**Objectif :** Comprendre le hash SHA-256 basique

**Concepts clés :**
- `MessageDigest.getInstance("SHA-256")`
- Conversion bytes → hexadécimal
- Déterminisme du hash (même entrée = même sortie)

**Résultat attendu :** Hash de tous les prénoms de votre classe

### Partie 2 : Proof of Work (Mining)

**Objectif :** Simuler le principe du mining blockchain

**Concepts clés :**
- Recherche de nonce (nombre arbitraire)
- Condition : hash commençant par "0000"
- Complexité computationnelle

**Résultat attendu :** Plus petit nonce pour chaque prénom

⚠️ **Attention :** Cette partie peut prendre plusieurs minutes selon votre machine !

### Partie 3 : BCrypt adaptatif

**Objectif :** Comprendre le hash sécurisé pour mots de passe

**Concepts clés :**
- `BCryptPasswordEncoder` de Spring Security
- Sel aléatoire intégré
- Fonction `matches()` pour vérification
- Coût adaptatif

**Résultat attendu :** Comprendre pourquoi deux hash du même mot de passe sont différents mais `matches()` fonctionne

### Partie 4 : HMAC-SHA256

**Objectif :** Hash authentifié avec clé secrète

**Concepts clés :**
- `Mac.getInstance("HmacSHA256")`
- Authentification ET intégrité
- Recherche de clé par force brute

**Défi :** Trouver la clé secrète qui transforme "Diginamic c'est chouette" en "rFmL9AfdBKWnjSnRAxF/vLMvZXk1S+zUR21tjzVXrkA="

## 🔍 Points d'attention pour l'apprentissage

### Sécurité
- **SHA-256** : Rapide mais inadapté aux mots de passe (vulnérable aux rainbow tables)
- **BCrypt** : Lent par design, résistant aux attaques par dictionnaire
- **HMAC** : Authentification cryptographique, utilisé dans les API

### Performance
- **SHA-256** : Très rapide (millions de hash/seconde)
- **Proof of Work** : Intentionnellement coûteux (sécurité blockchain)
- **BCrypt** : Lent adaptatif (facteur de coût configurable)

### Cas d'usage
- **SHA-256** : Intégrité de fichiers, blockchain
- **BCrypt** : Stockage de mots de passe
- **HMAC** : JWT tokens, API signatures

## 🎯 Questions de révision

1. Pourquoi BCrypt génère-t-il un hash différent à chaque fois ?
2. Comment fonctionne la fonction `matches()` de BCrypt ?
3. Quelle est la différence entre hash et HMAC ?
4. Pourquoi le Proof of Work sécurise-t-il la blockchain ?
5. Dans quels cas utiliser SHA-256 vs BCrypt ?

## 🚀 Aller plus loin

### Extensions possibles
- Implémenter d'autres algorithmes (Argon2, PBKDF2)
- Créer une API REST avec authentification JWT
- Mesurer les performances de chaque algorithme
- Implémenter un mini-blockchain

### Ressources
- [Spring Security Crypto Reference](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html)
- [OWASP Password Storage Guide](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
- [RFC 2104 - HMAC](https://tools.ietf.org/html/rfc2104)

---

**Bon apprentissage ! 🎓**