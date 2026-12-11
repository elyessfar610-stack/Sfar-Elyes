# Atelier guidé Kubernetes — Projet Elyes (Sfar-Elyes)

Adaptation de l'atelier "déployer, tester et scaler avec kubectl" au projet
**Sfar-Elyes** (API REST Spring Boot + application Angular + MySQL).

**Auteur :** Elyes Sfar  
**Dépôt :** https://github.com/elyessfar610-stack/Sfar-Elyes.git  
**Namespace dédié :** `devops`

---

## Prérequis

- `kubectl` installé
- Un cluster local actif (Minikube, Docker Desktop, ou Killercoda kubeadm)
- Deux fenêtres de terminal (la seconde sert à la partie 6)

Vérification :

```bash
kubectl version --client
kubectl get nodes
```

Résultat attendu : un nœud avec le statut `Ready`.

---

## Partie 1 : Découvrir le cluster

```bash
kubectl cluster-info
kubectl get nodes -o wide
kubectl get namespaces
```

Ce que vous voyez : l'adresse de l'API Server, les nœuds, et les namespaces par défaut
(`default`, `kube-system`, `kube-public`, `kube-node-leaks`). Le namespace `devops`
n'existe pas encore.

---

## Partie 2 : Créer et utiliser le namespace devops

```bash
kubectl create namespace devops
kubectl get namespaces
```

Résultat attendu : `devops` apparaît avec le statut `Active`.

Deux façons de travailler :

- Option A : ajouter `-n devops` à chaque commande.
- Option B (recommandée) : définir `devops` comme namespace par défaut.

```bash
kubectl config set-context --current --namespace=devops
kubectl config view --minify | grep namespace
```

Résultat attendu : la seconde commande affiche `namespace: devops`.

> Dans la suite, les commandes utilisent `-n devops`. Si vous avez choisi l'option B,
> le flag est facultatif.

---

## Partie 3 : Déployer MySQL et le backend avec 2 réplicas

D'abord MySQL (base `test_db`) :

```bash
kubectl apply -f k8s/mysql-devops.yaml
kubectl get pods -n devops
kubectl get services -n devops
```

Puis le backend Spring Boot (2 réplicas, image `sfar-elyes-backend:latest`) :

```bash
kubectl apply -f k8s/backend-devops.yaml
kubectl get deployments -n devops
kubectl get replicasets -n devops
kubectl get pods -o wide -n devops
```

Résultat attendu :

```
NAME         READY   UP-TO-DATE   AVAILABLE   AGE
backend-app  2/2     2            2           20s
```

Deux Pods `backend-app-<hash>-<id>` au statut `Running`. Si vous voyez
`ContainerCreating`, patientez quelques secondes et relancez.

Vérifiez aussi que rien n'a été créé dans `default` :

```bash
kubectl get pods -n default
```

> Vous avez créé un Deployment, qui a créé un ReplicaSet, qui a créé 2 Pods,
> le tout dans le namespace `devops`.

---

## Partie 4 : Inspecter les ressources

Remplacez `<nom-du-pod>` par le nom d'un de vos Pods backend.

```bash
kubectl describe deployment backend-app -n devops
kubectl describe pod <nom-du-pod> -n devops
kubectl logs <nom-du-pod> -n devops
kubectl get pods --show-labels -n devops
```

Ce que vous voyez :
- `describe deployment` : le namespace, l'image, le nombre de réplicas, la stratégie RollingUpdate.
- `describe pod` : l'IP du Pod, le nœud, et en bas la section `Events` (pull de l'image, création du conteneur).
- `logs` : les journaux du conteneur Spring Boot.
- `--show-labels` : chaque Pod porte le label `app=backend-app`.

Pour une vue d'ensemble du namespace :

```bash
kubectl get all -n devops
```

> `describe` est votre premier réflexe en cas de problème : la section `Events` indique ce qui s'est passé.

---

## Partie 5 : Exposer et tester l'application

Les Pods ont des IP éphémères. Un Service fournit un point d'accès stable.
Vous allez d'abord créer un Service `ClusterIP`, puis le modifier en `NodePort`.

### 5.1 Créer un Service par défaut (ClusterIP)

Le backend est déjà exposé en `ClusterIP` par `k8s/backend-devops.yaml`. Vérifiez :

```bash
kubectl get service backend-service -n devops
kubectl get endpoints backend-service -n devops
```

Résultat attendu : un Service de type `ClusterIP` avec une `CLUSTER-IP`, un port `8080/TCP`
et `EXTERNAL-IP` à `<none>`. Les endpoints listent 2 adresses IP (celles des 2 Pods backend).

Tester le Service depuis votre machine avec une redirection de port :

```bash
kubectl port-forward service/backend-service 8080:8080 -n devops
```

Laissez tourner, puis dans un second terminal :

```bash
curl http://localhost:8080
```

Résultat attendu : la page d'accueil / les endpoints de votre API Spring Boot.

Arrêtez le port-forward avec `Ctrl+C` avant de continuer.

### 5.2 Modifier le Service en NodePort

Un Service `NodePort` ouvre en plus un port sur chaque nœud du cluster (entre 30000 et 32767),
ce qui rend l'application accessible depuis l'extérieur.

```bash
kubectl patch service backend-service -n devops -p '{"spec":{"type":"NodePort"}}'
kubectl get service backend-service -n devops
kubectl describe service backend-service -n devops
```

Résultat attendu : le type est maintenant `NodePort` et la colonne `PORT(S)` affiche
`8080:3xxxx/TCP`. La `CLUSTER-IP` n'a pas changé et les endpoints sont toujours les 2 mêmes Pods.

Tester l'accès via le NodePort :

- **Minikube :**
  ```bash
  minikube service backend-service --url -n devops
  ```

- **Docker Desktop (kind) :** le NodePort n'est **pas** publié sur `localhost`.
  Testez-le depuis l'intérieur du cluster avec un Pod curl temporaire (option A) :
  ```bash
  kubectl run curl-test --image=curlimages/curl --restart=Never -n devops -- \
    curl -s -o /dev/null -w "NodePort 3xxxx -> HTTP %{http_code}\n" http://<IP-du-noeud>:3xxxx/entreprise/all
  kubectl logs curl-test -n devops
  kubectl delete pod curl-test -n devops
  ```
  Remplacez `<IP-du-noeud>` par l'`INTERNAL-IP` affichée par `kubectl get nodes -o wide`
  (par exemple `172.19.0.3` pour le nœud `desktop-control-plane` ; l'IP change quand
  Docker Desktop redémarre).

Résultat attendu : `NodePort 3xxxx -> HTTP 200`.

---

## Partie 6 : Scaler l'application

Terminal 2 : suivez les changements en direct.

```bash
kubectl get pods -w -n devops
```

Terminal 1 : scale up à 5 réplicas.

```bash
kubectl scale deployment backend-app --replicas=5 -n devops
kubectl get deployment backend-app -n devops
kubectl get endpoints backend-service -n devops
```

Ce que vous voyez : dans le terminal 2, 3 nouveaux Pods passent par `Pending`,
`ContainerCreating` puis `Running` en quelques secondes. Les endpoints passent de
2 à 5 adresses.

Terminal 1 : scale down à 3 réplicas.

```bash
kubectl scale deployment backend-app --replicas=3 -n devops
kubectl get pods -n devops
kubectl get endpoints backend-service -n devops
```

Ce que vous voyez : 2 Pods passent à `Terminating` puis disparaissent. Les endpoints
retombent à 3 adresses.

> Scaler consiste à modifier le nombre de réplicas souhaité. Kubernetes se charge
> de converger vers cet état, et le Service s'adapte automatiquement.
> Arrêtez le suivi `-w` avec `Ctrl+C`.

> **Probes et démarrage lent :** Spring Boot met ici ~2 minutes à démarrer. Si la
> `livenessProbe` a un `initialDelaySeconds` trop court (60 s), Kubernetes tue les
> nouveaux Pods (`Exit Code 137`) et le scale up reste bloqué (`2/5`). Le manifeste
> `k8s/backend-devops.yaml` ajoute donc une `startupProbe` (30 × 10 s = 300 s) : les
> probes de liveness/readiness ne s'activent qu'une fois le démarrage terminé.

---

## Partie 7 : Observer l'auto-réparation (self-healing)

Terminal 2 : relancez le suivi.

```bash
kubectl get pods -w -n devops
```

Terminal 1 : supprimez un Pod backend.

```bash
kubectl get pods -n devops
kubectl delete pod <nom-d-un-pod> -n devops
kubectl get pods -n devops
```

Ce que vous voyez : le Pod supprimé passe à `Terminating`, et un nouveau Pod
(avec un nom différent) apparaît presque immédiatement. Le total reste à 3.

> Le ReplicaSet compare en continu l'état réel à l'état souhaité et corrige l'écart.
> C'est le principe déclaratif de Kubernetes : vous décrivez l'état voulu, le cluster le maintient.

---

## Partie 8 : Aller plus loin avec le YAML (optionnel, déclaratif)

Visualisez le Deployment sous forme de manifeste :

```bash
kubectl get deployment backend-app -n devops -o yaml
```

Générez un squelette sans rien créer :

```bash
kubectl create deployment backend-app --image=sfar-elyes-backend:latest --replicas=2 -n devops --dry-run=client -o yaml > backend-demo.yaml
```

Modifiez `backend-demo.yaml` (par exemple `replicas: 4`), puis appliquez :

```bash
kubectl apply -f backend-demo.yaml
kubectl get pods -n devops
```

> En production, on versionne des fichiers YAML et on utilise `kubectl apply`
> plutôt que des commandes impératives.

---

## Partie 9 : Nettoyage

Supprimer le namespace supprime d'un coup toutes les ressources qu'il contient
(Deployment, ReplicaSet, Pods, Services, Secret, PVC).

```bash
kubectl delete namespace devops
kubectl get namespaces
kubectl get all -n devops
```

Résultat attendu : `devops` disparaît (statut `Terminating` brièvement), et la
dernière commande indique qu'aucune ressource n'est trouvée.

Si vous aviez modifié le namespace par défaut de votre contexte, remettez-le :

```bash
kubectl config set-context --current --namespace=default
```

---

## Récapitulatif des commandes

| Action | Commande |
|---|---|
| Créer le namespace | `kubectl create namespace devops` |
| Appliquer les manifests | `kubectl apply -f k8s/mysql-devops.yaml` (puis backend, frontend) |
| Lister les Pods | `kubectl get pods -n devops` |
| Décrire une ressource | `kubectl describe <ressource> <nom> -n devops` |
| Logs d'un Pod | `kubectl logs <pod> -n devops` |
| Exposer en NodePort | `kubectl patch service backend-service -n devops -p '{"spec":{"type":"NodePort"}}'` |
| Tester en local | `kubectl port-forward service/backend-service 8080:8080 -n devops` |
| Scaler | `kubectl scale deployment backend-app --replicas=5 -n devops` |
| Auto-réparation | `kubectl delete pod <nom> -n devops` |
| Appliquer du YAML | `kubectl apply -f backend-demo.yaml` |
| Nettoyer | `kubectl delete namespace devops` |

---

## Images et clés du projet Elyes

| Élément | Valeur |
|---|---|
| Image backend | `sfar-elyes-backend:latest` |
| Image frontend | `sfar-elyes-frontend:latest` |
| Base de données | `test_db` |
| Namespace | `devops` |
| Clé Sonar backend | `sfar-elyes` |
| Clé Sonar frontend | `sfar-elyes-frontend` |

> Ce guide est à exécuter manuellement sur votre cluster (kubectl). Les fichiers YAML
> sont déjà dans le dossier `k8s/` du projet.
