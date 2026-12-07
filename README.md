# SecureTask : mini-projet DevSecOps

SecureTask est un gestionnaire de tâches multi-utilisateurs. Il sert de support à un projet DevSecOps complet, qui reproduit et enrichit 4 travaux pratiques : Git/Docker/GitHub Actions, Gitleaks et Trivy, SonarCloud, puis Prometheus et Grafana.

> Statut : application terminée et testée. Le pipeline CI/CD est ajouté étape par étape (voir [Feuille de route](#feuille-de-route)).

## Objectifs

- Développer une application web **sécurisée dès la conception** (Secure by Design, OWASP Top 10).
- L'intégrer dans un pipeline **GitHub Actions** qui bloque automatiquement le code vulnérable.
- Livrer une **image Docker** durcie, publiée sur Docker Hub.
- **Superviser** l'application avec Prometheus et Grafana.

## Fonctionnalités

- Inscription et connexion (mots de passe hachés avec BCrypt).
- Création, modification, clôture et suppression de **ses propres** tâches (titre, description, priorité, statut, échéance).
- API REST JSON `/api/tasks` (authentification HTTP Basic).
- Page d'administration `/admin/users` réservée au rôle `ADMIN`.
- Métriques Prometheus : JVM, requêtes HTTP, connexions réussies/échouées, tâches créées.

## Technologies

| Domaine | Outil |
| --- | --- |
| Langage, framework | Java 21, Spring Boot 4.2 (Web MVC, Security, Data JPA, Validation, Actuator) |
| Interface | Thymeleaf + CSS (aucun JavaScript) |
| Base de données | PostgreSQL 17, migrations Flyway ; H2 en mémoire pour les tests |
| Build et tests | Maven, JUnit 5, MockMvc, JaCoCo |
| Conteneurs | Docker (multi-étapes, non-root), Docker Compose |
| CI/CD | GitHub Actions, Docker Hub |
| Sécurité | Gitleaks, Trivy, SonarCloud, Semgrep (SAST), OWASP ZAP (DAST) |
| Supervision | Actuator + Micrometer, Prometheus, Grafana |

## Architecture

```
Développeur ──push──▶ GitHub ──▶ GitHub Actions
                                   1. secrets-scan (Gitleaks)
                                   2. build-test (Maven, JUnit, JaCoCo)
                                   3. sast (SonarCloud, Semgrep) + sca (Trivy fs)
                                   4. docker (build, test, Trivy image)
                                   5. publish (Docker Hub, branche main)
                                   6. dast (Compose éphémère + OWASP ZAP)
Docker Hub ──pull──▶ Poste local : SecureTask + PostgreSQL ──▶ Prometheus ──▶ Grafana
```

Code organisé en couches :

```
controller/  pages web (TaskWebController, AuthController, AdminController) et API (TaskApiController)
service/     logique métier ; le contrôle "une tâche n'est visible que par son propriétaire" est fait ici
repository/  accès aux données (Spring Data JPA, requêtes paramétrées)
model/       entités JPA (AppUser, Task)
dto/         objets d'échange validés (TaskForm, RegistrationForm, TaskResponse)
config/      SecurityConfig (3 chaînes de filtres), création de l'admin initial
exception/   gestion centralisée des erreurs (aucun détail technique renvoyé)
metrics/     compteurs Micrometer métier et sécurité
```

## Sécurité dès la conception

| Risque OWASP Top 10 | Mesure |
| --- | --- |
| A01 Contrôle d'accès | Toutes les requêtes filtrent par propriétaire (`findByIdAndOwner`) ; la tâche d'un autre renvoie 404 ; rôles USER/ADMIN ; refus par défaut |
| A02 Cryptographie | BCrypt (coût 12) ; aucun secret dans le code ; variables d'environnement |
| A03 Injection | JPA paramétré ; Bean Validation sur chaque entrée ; Thymeleaf échappe le HTML |
| A04 Conception | DTO séparés des entités : le client ne peut imposer ni `id` ni propriétaire |
| A05 Configuration | En-têtes CSP, X-Frame-Options, Referrer-Policy, Permissions-Policy ; Actuator limité à health/info/prometheus sur un port séparé ; aucune pile d'appels renvoyée |
| A07 Authentification | Mots de passe de 12 caractères minimum ; message d'erreur générique ; cookie `HttpOnly` + `SameSite=Strict` ; CSRF actif sur le site |
| A09 Journalisation | Compteur des échecs de connexion exposé à Prometheus ; aucun mot de passe journalisé |

Conteneur : image JRE Alpine, utilisateur non-root, `HEALTHCHECK`, et dans Compose `read_only`, `cap_drop: ALL`, `no-new-privileges`, Actuator publié sur `127.0.0.1` uniquement.

## Prérequis

- Java 21 (Temurin), Maven 3.9+, Git
- Docker Desktop (Windows) ou Docker Engine (Linux) avec Docker Compose v2

## Installation

```powershell
git clone https://github.com/<ton-pseudo>/securetask.git
cd securetask
```

Crée un fichier `.env` à la racine (il est ignoré par Git et ne doit jamais être commité) avec 2 lignes :

```ini
POSTGRES_PASSWORD=<mot de passe de la base>
ADMIN_PASSWORD=<mot de passe admin, 12 caractères minimum avec majuscule, minuscule et chiffre>
```

## Exécution locale

### Option A : tout dans Docker (recommandé)

```powershell
docker compose --env-file .env -f deploy/docker-compose.yml up -d --build
docker compose --env-file .env -f deploy/docker-compose.yml ps
```

- Application : http://localhost:8080
- Santé : http://localhost:8081/actuator/health
- Métriques : http://localhost:8081/actuator/prometheus

Arrêt : `docker compose --env-file .env -f deploy/docker-compose.yml down` (ajouter `-v` pour effacer aussi la base).

### Option B : application avec Maven, base dans Docker

```powershell
docker compose --env-file .env -f deploy/docker-compose.yml up -d db
$env:DB_PASSWORD = "<valeur de POSTGRES_PASSWORD dans .env>"
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "<mot de passe admin de 12 caractères minimum>"
mvn spring-boot:run
```

Sous Linux, remplacer `$env:NOM = "valeur"` par `export NOM="valeur"`.

### Construire le .jar comme dans le TP1

```powershell
mvn clean package
java -jar target/securetask-0.0.1-SNAPSHOT.jar   # nécessite aussi DB_PASSWORD et la base
```

## Tests

```powershell
mvn verify
```

27 tests (unitaires + intégration) : contrôle d'accès entre utilisateurs (IDOR), validation, CSRF, échappement XSS, rôles, en-têtes de sécurité, Actuator. Rapport de couverture : `target/site/jacoco/index.html`.

## Utiliser l'API

PowerShell (utiliser `curl.exe`, pas l'alias `curl`). Le JSON est placé dans un fichier, ce qui évite les problèmes de guillemets propres à PowerShell :

```powershell
Set-Content -Path task.json -Value '{"title":"Ma tâche","priority":"HIGH","status":"TODO"}' -Encoding utf8
curl.exe -u admin:<mot-de-passe> -H "Content-Type: application/json" --data-binary "@task.json" http://localhost:8080/api/tasks
curl.exe -u admin:<mot-de-passe> http://localhost:8080/api/tasks
```

Linux :

```bash
curl -u admin:<mot-de-passe> -H "Content-Type: application/json" \
  -d '{"title":"Ma tâche","priority":"HIGH","status":"TODO"}' http://localhost:8080/api/tasks
```

| Méthode | Chemin | Réponse |
| --- | --- | --- |
| GET | `/api/tasks` | 200, mes tâches |
| GET | `/api/tasks/{id}` | 200, ou 404 si la tâche n'existe pas ou n'est pas à moi |
| POST | `/api/tasks` | 201 + en-tête `Location`, ou 400 avec la liste des erreurs |
| PUT | `/api/tasks/{id}` | 200, 400 ou 404 |
| DELETE | `/api/tasks/{id}` | 204 ou 404 |

## Pipeline CI/CD

Décrit dans `.github/workflows/ci.yml` (ajouté aux étapes 4 à 13). Chaque job ne démarre que si le précédent a réussi.

| Contrôle | Bloque le pipeline si |
| --- | --- |
| Gitleaks | un secret est détecté |
| Tests Maven | un test échoue |
| SonarCloud | la Quality Gate échoue |
| Semgrep | un résultat de sévérité ERROR |
| Trivy (dépendances et image) | une CVE HIGH ou CRITICAL corrigeable |
| OWASP ZAP | une alerte de niveau FAIL |

## Feuille de route

- [x] Application, tests, Dockerfile, Docker Compose
- [ ] Dépôt GitHub, protection de `main`
- [ ] CI : build et tests
- [ ] Gitleaks
- [ ] Docker + Trivy, push Docker Hub
- [ ] SonarCloud
- [ ] Semgrep (SAST), Trivy fs (SCA)
- [ ] Prometheus, Grafana, alertes
- [ ] OWASP ZAP (DAST)

## Captures d'écran

Elles seront ajoutées dans `docs/screenshots/` au fil des étapes.

## Difficultés rencontrées et solutions

| Difficulté | Solution |
| --- | --- |
| Le compteur `securetask.tasks.created` n'apparaissait pas dans Prometheus | Le suffixe `_created` est réservé par le format OpenMetrics : compteur renommé `securetask.task.creations` |
| `/actuator/env` redirigeait vers la page de connexion au lieu d'être refusé | La chaîne de sécurité Actuator couvre aussi `/actuator/**` et refuse tout ce qui n'est pas health/info/prometheus |
