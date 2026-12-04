# DevOps — Application de gestion de projets

Application full-stack **Spring Boot** (backend) + **Angular** (frontend) utilisée dans le cadre du module **DevOps** (ESPRIT — UP ASI).

Le dépôt met en œuvre une chaîne CI/CD complète :

- Build et tests unitaires **Maven / JUnit 5 / Mockito**
- Tests unitaires **Angular / Vitest**
- Couverture de code **JaCoCo** (backend) et **V8** (frontend)
- Analyse statique **SonarQube** et **Quality Gate** bloquant
- **Deux pipelines Jenkins séparés** : un pour le backend, un pour le frontend
- Build de l'image Docker du backend

---

## 📁 Structure du projet

```
DevOps-AppGestionDesProjets/
├── backend/                    # API REST Spring Boot (Java 17+, Maven)
│   ├── src/main/java/tn/esprit/backend/
│   │   ├── controller/
│   │   ├── dto/                # Payloads des requêtes (pas d'entité JPA exposée)
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── service/
│   │   └── config/
│   ├── src/test/java/          # Tests JUnit + MockMvc
│   ├── pom.xml
│   ├── sonar-project.properties
│   └── Dockerfile
├── frontend/                   # Application Angular 22 (Node.js 22+, npm)
│   ├── src/app/
│   │   ├── components/
│   │   ├── models/
│   │   ├── pages/
│   │   └── services/
│   ├── angular.json            # Couverture activée + seuils à 80 %
│   ├── package.json
│   └── sonar-project.properties
├── Jenkinsfile.backend         # Pipeline Jenkins du backend
├── Jenkinsfile.frontend        # Pipeline Jenkins du frontend
└── README.md
```

---

## 🧩 Modèle de données

Le projet simule une application de gestion de projets pour une organisation composée d'entreprises, d'équipes et de projets.

| Entité | Description |
|---|---|
| `Entreprise` | Nom et adresse, regroupe plusieurs équipes |
| `Equipe` | Appartient à une entreprise, nom et spécialité, travaille sur plusieurs projets |
| `Projet` | Sujet de travail partagé entre plusieurs équipes |
| `ProjetDetaille` | Détails techniques : technologie, coût provisoire, date de début |

---

## ⚙️ Prérequis

| Outil | Version minimale | Vérification |
|---|---|---|
| Java JDK | 17 (21 recommandé) | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| Node.js | 22.22+ | `node -v` |
| npm | 11+ | `npm -v` |
| MySQL | 8.0+ | `mysql --version` |
| Docker | 20+ *(optionnel)* | `docker -v` |

---

## 🗄️ Configuration de la base de données

Aucun identifiant n'est stocké dans le dépôt. Le backend lit la configuration depuis des variables d'environnement :

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=${JPA_DDL_AUTO:validate}
app.cors.allowed-origins=${APP_CORS_ALLOWED_ORIGINS}
```

Exemple pour un développement local (PowerShell) :

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/test_db?createDatabaseIfNotExist=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="root"
$env:JPA_DDL_AUTO="update"
$env:APP_CORS_ALLOWED_ORIGINS="http://localhost:4200"
```

> `application-local.properties` (non versionné) peut aussi contenir ces valeurs.
> La base `test_db` est créée automatiquement au premier démarrage.

---

## 🚀 Lancer le projet

### 1. Backend — Spring Boot

```bash
cd backend
mvn spring-boot:run
```

Le backend démarre sur **http://localhost:8080**.

Vérification : `http://localhost:8080/entreprise/all` doit retourner `[]`.

### 2. Frontend — Angular

> Ouvrir un **second terminal** sans fermer celui du backend.

```bash
cd frontend
npm ci          # installation reproductible depuis package-lock.json
npm start       # ng serve
```

L'application s'ouvre sur **http://localhost:4200**.

---

## 🧪 Tests et couverture

### Backend

```bash
cd backend
mvn clean verify
```

- 70+ tests JUnit 5 / Mockito / MockMvc
- Rapport JaCoCo : `backend/target/site/jacoco/index.html`
- Rapport XML lu par SonarQube : `backend/target/site/jacoco/jacoco.xml`
- Exécution des tests sur une base H2 en mémoire (aucun MySQL requis)

### Frontend

```bash
cd frontend
npm run test:ci          # ng test --watch=false, coverage activée
```

- 69 tests Vitest
- Rapport lcov : `frontend/coverage/frontend/lcov.info`
- Seuils de couverture configurés dans `angular.json` : **80 %** (statements, branches, functions, lines)

---

## 🔍 Qualité du code — SonarQube

Chaque partie du projet possède son propre projet SonarQube :

| Partie | Clé SonarQube | Nom | Rapport de couverture |
|---|---|---|---|
| Backend | `sfar-elyes` | Sfar-Elyes | `target/site/jacoco/jacoco.xml` |
| Frontend | `sfar-elyes-frontend` | Sfar-Elyes-Frontend | `coverage/frontend/lcov.info` |

### Dimensions SQALE suivies

| Dimension | Objectif |
|---|---|
| Fiabilité (bugs) | Note **A**, 0 bug |
| Sécurité (vulnérabilités) | Note **A**, 0 vulnérabilité |
| Maintenabilité (code smells) | Note **A**, dette technique minimale |
| Couverture | **≥ 80 %** |
| Duplications | **< 3 %** |

### Corrections apportées

- Suppression du projet dupliqué `backend/backend` (source de duplication)
- Suppression des identifiants en clair (`application.properties` → variables d'environnement)
- Configuration CORS centralisée et restreinte (plus de `@CrossOrigin("*")`)
- **DTO de requête** pour les contrôleurs : les entités JPA ne sont plus exposées dans les `@RequestBody`
  (correction des 8 vulnérabilités **java:S4684** / mass assignment)
- Exclusion de `application-local.properties` de l'analyse
- Exclusions de couverture pour le code boilerplate (`entity`, `repository`, `config`, classe main)
- Exclusion des entités et des fichiers de test du calcul des duplications

### Exclusions

- `backend/sonar-project.properties` : sources, tests, rapports Surefire/JaCoCo, exclusions de couverture et CPD
- `frontend/sonar-project.properties` : sources, specs, fichiers générés, rapport lcov et exclusions CPD

---

## 🔧 Pipelines Jenkins (CI/CD)

Le dépôt contient **deux pipelines indépendants**. Créer deux jobs Jenkins de type *Pipeline script from SCM* pointant vers le même dépôt :

| Job Jenkins | Script path | Déclencheur |
|---|---|---|
| `Sfar-Elyes-Backend` | `Jenkinsfile.backend` | Push / Pull Request |
| `Sfar-Elyes-Frontend` | `Jenkinsfile.frontend` | Push / Pull Request |

> Ne plus utiliser l'ancien `Jenkinsfile` unique : il a été remplacé par les deux fichiers ci-dessus.

### Outils à configurer dans Jenkins

*Manage Jenkins → Tools* :

| Outil | Nom attendu | Remarque |
|---|---|---|
| JDK | `JDK21` | Java 21 |
| Maven | `Maven3` | Maven 3.9+ |

Le pipeline frontend utilise le **Node.js 22.22+** installé dans `C:\Program Files\nodejs`
(présent dans le `PATH` de l'agent Jenkins) et l'image Docker
`sonarsource/sonar-scanner-cli` pour l'analyse. Aucun outil supplémentaire à déclarer
dans Jenkins.

*Manage Jenkins → System → SonarQube servers* :

- Nom : `SonarQube`
- URL du serveur : `http://127.0.0.1:9000`
- Token : token généré dans SonarQube (*My Account → Security*)

Configurer également le **webhook** SonarQube vers Jenkins
(`http://host.docker.internal:8082/sonarqube-webhook/` : SonarQube tourne dans Docker et
doit joindre Jenkins sur le port 8082 de l'hôte)
pour que l'étape `waitForQualityGate` se termine immédiatement.

### Pipeline backend

```
Checkout → Build + Tests + JaCoCo → Analyse SonarQube → Quality Gate → Docker Build (main)
```

- `mvn -B clean verify` : tests + rapport JaCoCo
- `mvn ...:sonar` : analyse avec la couverture
- `waitForQualityGate abortPipeline: true` : le build échoue si le Quality Gate échoue
- Image Docker : `sfar-elyes-backend:<BUILD_NUMBER>` et `sfar-elyes-backend:latest`

### Pipeline frontend

```
Checkout → npm ci → Tests + couverture → Analyse SonarQube → Quality Gate → Build Angular
```

- `npm ci` : installation reproductible
- `npm run test:ci` : tests Vitest + couverture lcov (seuil 80 %)
- normalisation des chemins lcov (`\` → `/`) pour le scanner Linux
- `sonar-scanner` (image Docker `sonarsource/sonar-scanner-cli`) : analyse du projet `sfar-elyes-frontend`
- `npm run build` : build de production Angular

---

## 🔌 Endpoints REST disponibles

### Entreprise — `/entreprise`

| Méthode | URL | Corps de requête |
|---|---|---|
| GET | `/entreprise/all` | — |
| GET | `/entreprise/get/{id}` | — |
| POST | `/entreprise/add` | `EntrepriseRequest` |
| PUT | `/entreprise/update` | `EntrepriseRequest` |
| DELETE | `/entreprise/delete/{id}` | — |

### Equipe — `/equipe`

| Méthode | URL | Corps de requête |
|---|---|---|
| GET | `/equipe/all` | — |
| GET | `/equipe/get/{id}` | — |
| POST | `/equipe/add` | `EquipeRequest` (`entrepriseId` optionnel) |
| PUT | `/equipe/update` | `EquipeRequest` |
| DELETE | `/equipe/delete/{id}` | — |
| GET | `/equipe/by-entreprise/{entrepriseId}` | — |
| PUT | `/equipe/assign-entreprise/{equipeId}/{entrepriseId}` | — |
| PUT | `/equipe/assign-projet/{equipeId}/{projetId}` | — |

### Projet — `/projet`

| Méthode | URL | Corps de requête |
|---|---|---|
| GET | `/projet/all` | — |
| GET | `/projet/get/{id}` | — |
| POST | `/projet/add` | `ProjetRequest` |
| PUT | `/projet/update` | `ProjetRequest` |
| DELETE | `/projet/delete/{id}` | — |

### Projet Détaillé — `/projet-detaille`

| Méthode | URL | Corps de requête |
|---|---|---|
| GET | `/projet-detaille/all` | — |
| GET | `/projet-detaille/get/{id}` | — |
| POST | `/projet-detaille/add` | `ProjetDetailleRequest` (`projetId` optionnel) |
| PUT | `/projet-detaille/update` | `ProjetDetailleRequest` |
| DELETE | `/projet-detaille/delete/{id}` | — |
| GET | `/projet-detaille/by-projet/{projetId}` | — |
| PUT | `/projet-detaille/assign-projet/{pdId}/{projetId}` | — |

Exemple de création d'une équipe :

```json
{
  "nom": "Alpha Team",
  "specialite": "Backend",
  "entrepriseId": 1
}
```

---

## 🛠️ Stack technique

| Couche | Technologie |
|---|---|
| Backend | Spring Boot 4.1, Spring Data JPA, Spring Web MVC |
| Base de données | MySQL 8.0 (H2 pour les tests) |
| ORM | Hibernate |
| Utilitaires | Lombok |
| Tests backend | JUnit 5, Mockito, MockMvc, JaCoCo |
| Frontend | Angular 22 (Standalone Components, Signals) |
| HTTP Client | Angular HttpClient |
| Tests frontend | Vitest + V8 coverage |
| Build backend | Apache Maven |
| Build frontend | npm / Angular CLI |
| CI/CD | Jenkins (2 pipelines) + SonarQube |
| Conteneurisation | Docker |

---

## 👤 Auteur

**ESPRIT — UP ASI**
