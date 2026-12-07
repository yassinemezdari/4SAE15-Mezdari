# 4SAE15-Mezdari – Projet DevOps : Application de gestion des projets

Application **Spring Boot (backend) + Angular (frontend) + MySQL**, avec une chaîne DevOps
complète dans **un seul pipeline Jenkins** (`Jenkinsfile` à la racine).

## Structure

```
4SAE15-Mezdari/
├── backend/            API Spring Boot (src/, pom.xml, Dockerfile)
├── frontend/           Application Angular (Dockerfile + nginx.conf)
├── docker-compose.yml  Lancement manuel de toute la stack
├── Jenkinsfile         Pipeline CI/CD complet
└── README.md
```

## Pipeline Jenkins

| # | Stage | Atelier | Commande principale |
|---|---|---|---|
| 1 | Checkout GIT | Intégration continue | `git` (GitHub, credentials `github-credentials`) |
| 2 | Build Maven | Intégration continue | `mvn clean compile` |
| 3 | Tests unitaires | Intégration continue | `mvn test` (+ rapport JUnit et couverture JaCoCo) |
| 4 | Analyse SonarQube | Atelier 6 | `mvn sonar:sonar` |
| 5 | Quality Gate | Atelier 6 | `waitForQualityGate` (arrête le pipeline si échec) |
| 6 | Package | Intégration continue | `mvn package` + archivage du `.jar` |
| 7 | Docker Build | Ateliers 3 et 4 | `docker build -t backend-app:latest backend` · `docker build -t frontend-app:latest frontend` |
| 8 | Docker Push – registre privé | Atelier 4 | `docker login localhost:5000` · `docker tag` · `docker push` |
| 9 | Docker Push – Docker Hub | Atelier 3 | `docker push medyassinemez/mezdarimedyassine-4sae15-gestionprojets-*` |
| 10 | Déploiement MySQL | Atelier 4 | `docker run -d --name mysql ... mysql:8.0` |
| 11 | Déploiement backend-app | Atelier 4 | `docker rm -f backend-app` · `docker pull` · `docker run -d --name backend-app ...` |
| 12 | Déploiement frontend | Atelier 3 | `docker run -d --name frontend-app -p 4200:80 ...` |
| 13 | Vérification | Atelier 4 | `docker ps` · `docker logs backend-app` |

Le pipeline est déclenché automatiquement à chaque `git push` (webhook GitHub → ngrok → Jenkins).

## Prérequis dans Jenkins

- Outils : `JAVA_HOME` (JDK) et `M2_HOME` (Maven)
- Credentials : `github-credentials`, `sonar-token`, `registry-credentials`, `dockerhub-credentials`
- Serveur SonarQube nommé `SonarQube` (http://192.168.33.10:9000) + webhook SonarQube → `http://192.168.33.10:8080/sonarqube-webhook/`
- Registre Docker privé `registry:2` sur `localhost:5000`

## Accès

| Service | URL |
|---|---|
| Application (Angular) | http://192.168.33.10:4200 |
| API (Spring Boot) | http://192.168.33.10:8089/entreprise/all |
| Jenkins | http://192.168.33.10:8080 |
| SonarQube | http://192.168.33.10:9000 |
