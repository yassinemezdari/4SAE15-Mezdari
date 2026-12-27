#!/usr/bin/env bash
# Après une modification du code : tests + build, images, chargement dans Minikube, déploiement
set -euo pipefail
SRC="$(cd "$(dirname "$0")/.." && pwd)"
B="$(mktemp -d)"      # copie de travail Linux : plus rapide que /mnt/c, projet non modifié
# les fichiers de target/ appartiennent à root (créés par le conteneur Maven)
trap 'docker run --rm -v "$B":/w maven:3.9-eclipse-temurin-17 rm -rf /w/backend /w/frontend; rmdir "$B"' EXIT
tar -C "$SRC" --exclude=node_modules --exclude=target --exclude=dist --exclude=.angular -cf - backend frontend | tar -C "$B" -xf -

docker run --rm -v "$B/backend":/src -v maven-cache:/root/.m2 -w /src \
    maven:3.9-eclipse-temurin-17 mvn -B -ntp -q clean package
docker build -q -t backend-app:k8s  "$B/backend"
docker build -q -t frontend-app:k8s "$B/frontend"
minikube image load backend-app:k8s
minikube image load frontend-app:k8s

kubectl apply -f "$SRC/k8s/"
kubectl rollout restart deploy/backend deploy/frontend
kubectl rollout status deploy/backend  --timeout=300s
kubectl rollout status deploy/frontend --timeout=120s
kubectl get pods
