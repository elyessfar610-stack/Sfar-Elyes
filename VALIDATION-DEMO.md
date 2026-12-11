# Validation DevOps — Projet Sfar-Elyes

> Dossier de démonstration pour la soutenance.
> Auteur : Elyes Sfar — dépôt : https://github.com/elyessfar610-stack/Sfar-Elyes.git

---

## A. Audit réalisé (état vérifié)

| Point demandé | État | Preuve / remarque |
|---|---|---|
| Déclencheur automatique sur push GitHub | **OK — configuré et prouvé** | Jenkins exposé par ngrok, webhook GitHub actif (livraisons `push`/`ping` en **200**). Builds démarrés avec la cause **« Started by GitHub push by elyessfar610-stack »** (backend #26/#27, frontend #10). **Voir section B.1.** |
| Checkout depuis GitHub | OK | `checkout scm`, URL `https://github.com/elyessfar610-stack/Sfar-Elyes.git`, branche `*/main`. |
| Build Maven | OK | `mvn -B clean verify` (backend). |
| Tests backend | OK — **67 tests**, 0 échec | Surefire : 67/67 verts dans le build #26 (33 tests contrôleur + 34 tests service). |
| Tests frontend | OK — **69 tests** | 69 `it()` répartis sur 10 fichiers `.spec.ts`. |
| Couverture backend | OK — JaCoCo **98,3 % lignes** (117/119), 98,0 % instructions, 75 % branches, 97,2 % méthodes | `backend/target/site/jacoco/jacoco.csv`. |
| Couverture frontend | OK — lcov **100 % lignes** (100/100), 100 % fonctions (56/56), 97,19 % branches (104/107) | Sortie de `npm run test:ci` + `coverage/frontend/lcov.info`. |
| SonarQube | OK | Serveur `sonarqube:community` 26.11 sur `http://localhost:9000`. Quality Gate **OK** sur les 2 projets (builds #26/#27 backend et #10 frontend), vérifié via l'API (`ci/wait-quality-gate.ps1`). |
| Build image backend | OK | `backend/Dockerfile` → `docker build -t sfar-elyes-backend:<build> -t sfar-elyes-backend:latest`. |
| Build image frontend | **Corrigé aujourd'hui** | `frontend/Dockerfile` existait mais `frontend/nginx.conf` manquait (le `COPY nginx.conf` aurait échoué) et le Jenkinsfile ne construisait pas l'image. Ajout de `nginx.conf`, `.dockerignore` et d'une étape `Docker Build`. |
| Push des images | **Non fait** | Les pipelines font `docker build` en local, pas de `docker push` (pas de registry). Le cluster Docker Desktop consomme les images locales. |
| Déploiement Kubernetes | OK (manuscrit) | Manifests dans `k8s/` ; déploiement via `kubectl apply`. Aucune étape `kubectl` dans les Jenkinsfiles. |
| Dépôt GitHub à jour | OK | `main` synchronisé avec `origin/main` (dernier commit `f426f74`). |

---

## B. Déroulé de la démonstration, étape par étape

### B.0 Préparation (5 min avant)

```powershell
# 1) Docker Desktop démarré + Kubernetes activé (icône verte)
kubectl get nodes

# 2) Jenkins (service Windows) sur http://localhost:8082
Get-Service Jenkins

# 3) SonarQube sur http://localhost:9000
docker ps --filter name=sonarqube

# 4) Ouvrir le dossier du projet
cd C:\Users\User\Documents\Elyes\DevOps-AppGestionDesProjets-main
```

---

### B.1 Déclenchement automatique sur push GitHub — **déjà configuré et prouvé**

**Ce qui est en place :**

| Élément | Valeur |
|---|---|
| Déclencheur Jenkins | `GitHubPushTrigger` (« GitHub hook trigger for GITScm polling ») sur les 2 jobs |
| Tunnel public | `https://hurried-slouching-delicacy.ngrok-free.dev` → `http://localhost:8082` |
| Webhook GitHub | id `723889690`, URL `https://hurried-slouching-delicacy.ngrok-free.dev/github-webhook/`, content type `application/json`, événement **push**, actif |
| Preuve | GitHub → *Recent Deliveries* : `push → 200`, `ping → 200` |
| Preuve Jenkins | builds #26/#27 backend et #10 frontend : **Started by GitHub push by elyessfar610-stack** |

**Le point à expliquer :** l'URL de Jenkins est `http://localhost:8082/` ; GitHub (sur Internet)
ne peut pas joindre un localhost. C'est le tunnel ngrok qui expose Jenkins et permet au webhook
d'arriver. Le trigger `GitHubPushTrigger` est bien coché, il n'y a **ni cron ni pollSCM**.

**Si le tunnel doit être relancé (l'URL gratuite change à chaque démarrage) :**

```powershell
ngrok http 8082
```

puis GitHub → dépôt `Sfar-Elyes` → **Settings → Webhooks** → sélectionner le webhook →
**Edit** → coller la nouvelle URL `https://<nouvelle-url>.ngrok-free.app/github-webhook/` →
**Update webhook**.

**Pour prouver le déclenchement en direct :**

```powershell
cd C:\Users\User\Documents\Elyes\DevOps-AppGestionDesProjets-main
git commit --allow-empty -m "chore(ci): demo GitHub push -> Jenkins"
git push origin main
```

**Preuve à montrer :** le build démarre **tout seul** dans Jenkins ; la page du build affiche
`Started by GitHub push by elyessfar610-stack` et la console a cette ligne en **toute première
ligne**. Côté GitHub, la livraison du webhook répond **200**.

> Sans tunnel actif, on peut montrer la configuration (case cochée + webhook actif), mais le
> déclenchement live ne peut pas être prouvé.

---

### B.2 Checkout (dans Jenkins)

Build → onglet **Console Output** :

```
Checking out Revision 65003df... (refs/remotes/origin/main)
Commit message: "feat(frontend): ..."
```

À montrer : « Jenkins récupère le code depuis GitHub, pas depuis mon disque. »

---

### B.3 Build Maven (backend)

Dans la console :

```
[INFO] Building backend 1.0.0
[INFO] BUILD SUCCESS
[INFO] Total time: ...
```

Commande : `mvn -B clean verify`.

---

### B.4 Tests — 67 backend / 69 frontend

**Backend (Surefire) — à montrer dans la console :**

```
[INFO] Tests run: 67, Failures: 0, Errors: 0, Skipped: 0
```

Tableau fonctionnalité → tests (à recopier dans le rapport) :

| Fonctionnalité | Tests contrôleur | Tests service | Ce qui est vérifié |
|---|---:|---:|---|
| **Entreprise** | 6 | 6 | Ajout, modification, suppression, lecture par id (trouvé / non trouvé), liste complète |
| **Équipe** | 11 | 12 | CRUD, équipes par entreprise, affectation à une entreprise, affectation à un projet, cas d'erreur (équipe/entreprise/projet inexistant) |
| **Projet** | 6 | 6 | Ajout, modification, suppression, lecture par id (trouvé / non trouvé), liste complète |
| **Projet détaillé** | 9 | 10 | CRUD, projets détaillés par projet, affectation à un projet, cas d'erreur |
| **Contexte Spring** | 1 | — | Le contexte Spring Boot démarre (`contextLoads`) |
| **Total** | **33** | **34** | **67 tests, 0 échec** |

**Frontend (69 tests) :**

| Fichier | Tests | Ce qui est vérifié |
|---|---:|---|
| `app.spec.ts` | 2 | Création de l'app, navbar + router-outlet |
| `navbar.spec.ts` | 3 | Liens de navigation, marque, footer |
| `entreprises.spec.ts` | 10 | Liste, état vide, formulaire, édition, création, suppression + confirmation |
| `equipes.spec.ts` | 11 | Idem + sélection d'entreprise, création avec/sans entreprise |
| `projets.spec.ts` | 10 | Liste, état vide, formulaire, création, modification, suppression |
| `projets-detailles.spec.ts` | 11 | Idem + sélection de projet, création avec/sans projet |
| `entreprise.service.spec.ts` | 5 | GET all / GET by id / POST / PUT / DELETE |
| `equipe.service.spec.ts` | 6 | Idem + affectation à une entreprise |
| `projet.service.spec.ts` | 5 | GET all / GET by id / POST / PUT / DELETE |
| `projet-detaille.service.spec.ts` | 6 | Idem + affectation à un projet |
| **Total** | **69** | |

À montrer : Jenkins → build → **Test Result** (67), et la console frontend avec les 69 tests.

---

### B.5 Couverture

**Backend (JaCoCo)** — montrer `http://localhost:8082/job/Sfar-Elyes-Backend/<build>/jacoco/`
ou le fichier `backend/target/site/jacoco/index.html` :

- Lignes : **98,3 %**
- Instructions : **98,0 %**
- Branches : **75,0 %**
- Méthodes : **97,2 %**

**Frontend (lcov)** — console Jenkins :

```
Statements : 100% ( 143/143 )
Branches   : 97.19% ( 104/107 )
Functions  : 100% ( 56/56 )
Lines      : 100% ( 100/100 )
```

À montrer : `coverage/frontend/lcov.info` et le résumé ci-dessus.

---

### B.6 SonarQube — état initial vs état final

1. Ouvrir `http://localhost:9000` → se connecter.
2. Projet **Sfar-Elyes** (`?id=sfar-elyes`) et **Sfar-Elyes-Frontend** (`?id=sfar-elyes-frontend`).
3. **Screenshot 1 — état initial** : si vous n'avez pas conservé l'ancienne capture, ouvrez
   l'onglet **Activity** : le graphique montre l'évolution du Quality Gate et de la couverture
   dans le temps (les points rouges avant correction, vert après).
4. **Screenshot 2 — état final** : onglet **Overview** :
   - Quality Gate : **Passed / OK**
   - Coverage, Bugs, Vulnerabilities, Code Smells, Duplications
   - Fichier `backend/target/site/jacoco/jacoco.xml` et `coverage/frontend/lcov.info` importés.

À dire : « Le Quality Gate est **bloquant** : si le gate n'est pas OK, l'étape échoue et le build
s'arrête avant le build Docker. » Le pipeline interroge l'API SonarQube (`ci/wait-quality-gate.ps1`) :
il attend la fin de la tâche de calcul (`/api/ce/task`) puis lit le statut
(`/api/qualitygates/project_status`).

> **Pourquoi pas `waitForQualityGate` ?** SonarQube 26.x refuse d'envoyer son webhook vers une
> adresse privée (`localhost`, `host.docker.internal`, `172.x`…) : la notification n'arrive jamais
> et le build attendait jusqu'au timeout. Le script contourne ce problème en interrogeant
> directement l'API — plus fiable pour la démonstration.

---

### B.7 Construction des images Docker

Montrer les deux Dockerfiles (pas besoin de relancer le build pendant la soutenance si l'image
existe déjà) :

```powershell
docker images | Select-String "sfar-elyes"
```

Résultat attendu :

```
sfar-elyes-backend:latest    ... 
sfar-elyes-frontend:latest   ...
```

Expliquer :

- **Backend** : `FROM eclipse-temurin:21-jre`, copie du jar `target/backend-1.0.0.jar`, expose 8080.
- **Frontend** : build multi-étapes `node:22-alpine` → `npm ci` + `ng build` → copie du `dist`
  dans `nginx:alpine` avec `nginx.conf`, expose 80.

---

### B.8 Clarification : « 4 images : back, front, sonar, mysql »

**Formulation correcte à donner à la prof :**

| Image | Origine | Construite par Jenkins ? |
|---|---|---|
| `sfar-elyes-backend` | `backend/Dockerfile` | **Oui** (stage Docker Build) |
| `sfar-elyes-frontend` | `frontend/Dockerfile` | **Oui** (stage Docker Build, ajouté aujourd'hui) |
| `sonarqube:community` | image officielle Docker Hub | **Non**, tirée (`docker run`) |
| `mysql:8.0` | image officielle Docker Hub | **Non**, tirée par Kubernetes |
| `sonarsource/sonar-scanner-cli` | image officielle Docker Hub | **Non**, tirée pour l'analyse frontend |

Donc : **2 images sont construites** (backend, frontend) et **3 images officielles sont tirées**
(SonarQube, MySQL, scanner). Il n'y a **pas de `docker push`** : les images restent locales et
Kubernetes (Docker Desktop) les consomme directement.

---

### B.9 Déploiement de l'image vers Kubernetes

```powershell
cd C:\Users\User\Documents\Elyes\DevOps-AppGestionDesProjets-main

kubectl apply -f k8s/mysql-devops.yaml
kubectl apply -f k8s/backend-devops.yaml
kubectl apply -f k8s/frontend-devops.yaml

kubectl get pods -n devops
kubectl get deployments -n devops
kubectl get services -n devops
kubectl get pvc -n devops
```

Passer le backend en NodePort (Partie 5.2) :

```powershell
'{"spec":{"type":"NodePort"}}' | Set-Content -Encoding ASCII nodeport-patch.json
kubectl patch service backend-service -n devops --type merge --patch-file nodeport-patch.json
kubectl get service backend-service -n devops
```

Résultat : `8080:32002/TCP`.

Test (Docker Desktop/kind n'expose pas le NodePort sur localhost) :

```powershell
# Récupérer l'IP réelle du nœud (elle change quand Docker Desktop redémarre)
$ip = (kubectl get nodes -o wide --no-headers).Split(' ', [System.StringSplitOptions]::RemoveEmptyEntries)[5]
$ip

kubectl run curl-test --image=curlimages/curl --restart=Never -n devops -- `
  curl -s -o /dev/null -w "NodePort 32002 -> HTTP %{http_code}\n" http://${ip}:32002/entreprise/all
kubectl logs curl-test -n devops
kubectl delete pod curl-test -n devops
```

Attendu : `NodePort 32002 -> HTTP 200`.

**État vérifié le 11/12/2026** (cluster déjà déployé) :

```
backend-service   NodePort   10.96.33.237  8080:32002/TCP
frontend-service  ClusterIP  10.96.161.68  80/TCP
mysql             ClusterIP  None          3306/TCP
mysql-pvc         Bound       1Gi           RWO

5 pods Running : 2 backend + 2 frontend + 1 mysql
ClusterIP 10.96.33.237:8080 -> 200
NodePort 172.19.0.3:32002  -> 200
frontend-service (DNS)     -> 200
```

---

### B.10 Auto-réparation et scaling (déjà capturés dans le Word)

```powershell
kubectl scale deployment backend-app --replicas=5 -n devops
kubectl get pods -n devops
kubectl scale deployment backend-app --replicas=3 -n devops

kubectl delete pod <un-pod-backend> -n devops
kubectl get pods -n devops      # un nouveau pod apparaît, total = 3
```

> **Si la prof demande pourquoi certains pods backend ont `RESTARTS 1` :** au premier
> démarrage, le pod peut être créé avant que MySQL soit prêt. Spring Boot échoue alors
> (`Unable to determine Dialect...`), le conteneur sort, et Kubernetes le **redémarre
> automatiquement** : c'est le self-healing. Une fois MySQL disponible, le pod reste `1/1`.
> Pour éviter ce redémarrage, on peut ajouter un `initContainer` qui attend MySQL :
>
> ```yaml
> initContainers:
>   - name: wait-for-mysql
>     image: busybox:1.36
>     command: ['sh', '-c', 'until nc -z mysql 3306; do echo waiting for mysql; sleep 2; done']
> ```

---

## C. Réponses aux questions de déploiement

**Combien de pods ?**
Après un `apply` neuf : **5 pods** = 1 MySQL + 2 backend + 2 frontend.
(Pendant la démo de scaling, le backend peut être à 3 ou 5.)

**Combien de services ?**
**3 services** :
- `backend-service` — **NodePort** `8080:32002/TCP` (après le patch) ;
- `mysql` — **ClusterIP `None`** (headless), port 3306 ;
- `frontend-service` — **ClusterIP**, port 80.

**Quel pod est exposé ?**
Le **backend** (`app=backend-app`) est exposé à l'extérieur via le service `backend-service`
de type NodePort. Les pods MySQL et frontend ne sont pas exposés directement (accès interne
ou via `port-forward`).

**Type de service ?**
`ClusterIP` par défaut (mysql, frontend) et `NodePort` pour le backend.
`NodePort` ouvre un port sur chaque nœud (30000–32767) → ici **32002**.

**Qu'est-ce qu'un Deployment ?**
Un objet Kubernetes qui décrit l'**état souhaité** : image, nombre de réplicas, variables
d'environnement, probes. Il crée et gère un **ReplicaSet**, qui crée les **Pods**. Il assure :
- la **réconciliation** (recrée un pod supprimé = self-healing) ;
- le **scaling** (`replicas`) ;
- la **mise à jour progressive** (RollingUpdate) ;
- l'**historique** (`kubectl rollout undo`).

**PVC ou non ?**
**Oui, pour MySQL** : `mysql-pvc`, `ReadWriteOnce`, **1 Gi** (volume persistant des données).
Les pods backend et frontend sont **sans état** : pas de PVC (juste la base a besoin de
persistance).

---

## D. Points à corriger / vérifier avant la soutenance

- [x] `frontend/nginx.conf` créé (sinon build Docker frontend impossible).
- [x] Étape `Docker Build` ajoutée au `Jenkinsfile.frontend`.
- [x] Commits locaux poussés sur GitHub (`main` synchronisé, dernier commit `f426f74`).
- [x] Image `sfar-elyes-frontend:latest` construite et testée (build multi-étapes OK).
- [x] Pipelines verts de bout en bout : **backend #26/#27 SUCCESS** (67 tests, gate OK, image `sfar-elyes-backend:26`), **frontend #10 SUCCESS** (69 tests, couverture 100 % lignes, gate OK, image `sfar-elyes-frontend:10`).
- [x] `retry(2)` ajouté à l'étape `Test & Coverage` du frontend (protection contre le flake Vitest `Worker exited unexpectedly` quand backend + Sonar tournent en parallèle).
- [x] Cluster redéployé : 5 pods Running, backend NodePort 32002, PVC Bound.
- [x] Tests fonctionnels : ClusterIP 200, NodePort 200, frontend 200.
- [x] **Webhook GitHub → Jenkins** : ngrok actif + webhook id `723889690` ; livraisons `push`/`ping` en 200 ; builds démarrés avec la cause « GitHub push » (section B.1).
- [x] **Quality Gate** : vérification via API SonarQube (`ci/wait-quality-gate.ps1`), le webhook Sonar→Jenkins n'est plus nécessaire.
- [ ] Préparer les 2 captures SonarQube (initial / final).
- [ ] Enregistrer le document Word avec les captures Kubernetes.
- [ ] Optionnel : supprimer les 2 webhooks SonarQube `Jenkins` / `jenkins` (ils pointent vers
      `host.docker.internal:8082` et échouent : inutiles désormais). Administration → Configuration
      → Webhooks.
- [ ] Optionnel : ajouter une étape `kubectl apply -f k8s/` en fin de pipeline pour un CI/CD complet
      (attention : le service Jenkins tourne en `LocalSystem`, il faut lui fournir `KUBECONFIG`).

---

## E. Raccourci : commande unique de déploiement

```powershell
kubectl apply -f k8s/mysql-devops.yaml -f k8s/backend-devops.yaml -f k8s/frontend-devops.yaml
kubectl get pods,svc,pvc -n devops
```
