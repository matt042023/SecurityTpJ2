# 🧪 Guide de Test - TP 2b Cookies

## 🚀 Démarrage de l'application

1. **Compiler et lancer**
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

2. **Vérifier le démarrage**
    - Console doit afficher le banner du TP
    - Application accessible sur `http://localhost:8080`

## 🍪 Tests des endpoints

### Test 1 : Endpoint principal du TP

#### Avec Postman
1. **Créer une nouvelle requête GET**
    - URL : `http://localhost:8080/get-cookie`
    - Méthode : `GET`

2. **Envoyer la requête**
    - Réponse attendue : `"cookie posé avec succès"`
    - Status : `200 OK`

3. **Visualiser le cookie**
    - Onglet **"Cookies"** dans Postman
    - Voir le cookie `diginamic_session` avec sa valeur

4. **Examiner les headers de réponse**
    - Header `Set-Cookie` visible dans la réponse
    - Format : `diginamic_session=matthieu_tp2b_[timestamp]`

#### Avec le navigateur
1. **Ouvrir** `http://localhost:8080/get-cookie`
2. **Ouvrir DevTools** (F12)
3. **Aller à l'onglet Application/Storage > Cookies**
4. **Vérifier** le cookie `diginamic_session`

#### Avec curl
```bash
# Créer et sauvegarder les cookies
curl -c cookies.txt -v http://localhost:8080/get-cookie

# Voir le contenu du fichier cookies
cat cookies.txt

# Utiliser les cookies dans une autre requête
curl -b cookies.txt http://localhost:8080/read-cookie
```

### Test 2 : Lecture des cookies

#### Endpoint : `/read-cookie`
```bash
curl -b cookies.txt http://localhost:8080/read-cookie
```

**Réponse attendue :**
```json
{
  "message": "Cookies trouvés : 1",
  "cookies": {
    "diginamic_session": "matthieu_tp2b_1234567890"
  },
  "details": [...]
}
```

### Test 3 : Cookie sécurisé

#### Endpoint : `/get-secure-cookie`
- Test avec Postman ou navigateur
- Observer les options de sécurité (HttpOnly, SameSite, etc.)

### Test 4 : Suppression de cookie

#### Endpoint : `/delete-cookie`
```bash
# Supprimer le cookie par défaut
curl -b cookies.txt -c cookies.txt http://localhost:8080/delete-cookie

# Supprimer un cookie spécifique
curl -b cookies.txt -c cookies.txt "http://localhost:8080/delete-cookie?name=diginamic_session"
```

### Test 5 : Informations système

#### Endpoint : `/cookie-info`
- Donne des infos sur l'état actuel des cookies
- Instructions de test incluses dans la réponse

## 🔍 Points de vérification

### Dans Postman
- [ ] Cookie visible dans l'onglet "Cookies"
- [ ] Header `Set-Cookie` dans la réponse
- [ ] Persistence du cookie entre les requêtes

### Dans le navigateur
- [ ] F12 > Application > Cookies > localhost:8080
- [ ] Cookie `diginamic_session` présent
- [ ] Valeur du cookie cohérente

### Tests avancés
- [ ] Cookies multiples (`/test-multiple-cookies`)
- [ ] Options de sécurité (`/get-secure-cookie`)
- [ ] Suppression (`/delete-cookie`)
- [ ] Lecture après suppression

## 🐛 Résolution de problèmes

### Le cookie n'apparaît pas
1. **Vérifier la réponse HTTP**
    - Status 200 OK ?
    - Header `Set-Cookie` présent ?

2. **Dans Postman**
    - Onglet "Cookies" activé ?
    - Domain correct (localhost) ?

3. **Dans le navigateur**
    - DevTools ouvert avant la requête ?
    - Cookies autorisés ?

### Erreur 403/401
- Vérifier que `SecurityConfig` désactive l'authentification
- Redémarrer l'application

### Port déjà utilisé
```bash
# Vérifier les processus sur le port 8080
netstat -ano | findstr :8080

# Ou changer le port dans application.properties
server.port=8081
```

## 📊 Résultats attendus

### Endpoint `/get-cookie`
```http
HTTP/1.1 200 OK
Set-Cookie: diginamic_session=matthieu_tp2b_1693123456789
Content-Type: text/plain
Content-Length: 27

cookie posé avec succès
```

### Dans Postman - Onglet Cookies
```
Name: diginamic_session
Value: matthieu_tp2b_1693123456789
Domain: localhost
Path: /
```

### Dans le navigateur - DevTools
```
Name: diginamic_session
Value: matthieu_tp2b_1693123456789
Domain: localhost
Path: /
Expires/Max-Age: Session
Size: 45
HttpOnly: false
Secure: false
SameSite: Lax
```

## 🎯 Validation du TP

✅ **Critères de réussite :**
1. Application Spring Boot démarre correctement
2. Endpoint `/get-cookie` répond 200 OK
3. Cookie visible dans Postman ET navigateur
4. Cookie persiste entre les requêtes
5. Valeur du cookie conforme (nom + timestamp)

## 🚀 Extensions possibles

1. **Ajouter d'autres endpoints** (lecture, suppression)
2. **Tester les options de sécurité** (HttpOnly, Secure, SameSite)
3. **Gérer l'expiration** des cookies
4. **Créer une session** utilisateur complète

---

**Bon test ! 🍪**