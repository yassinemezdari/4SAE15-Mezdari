#!/usr/bin/env bash
# Démarre le cluster et ouvre l'application sur http://localhost:4200
# Garder ce terminal ouvert : WSL s'éteint (et Minikube avec) quand plus aucun terminal n'est ouvert.
set -euo pipefail
minikube status >/dev/null 2>&1 || minikube start --driver=docker --cpus=2 --memory=2048 --disk-size=20g

# Après un redémarrage, "rollout status" peut afficher un ancien état : on teste l'application elle-même
URL="http://$(minikube ip):30080/api/entreprise/all"
echo "Attente de l'application (frontend -> backend -> mysql)..."
ok=0
for _ in $(seq 100); do
    if curl -fs -m 3 -o /dev/null "$URL"; then ok=1; break; fi
    sleep 3
done
kubectl get pods
[ "$ok" = 1 ] || { echo "L'application ne répond pas. Voir : kubectl describe pods ; kubectl logs deploy/backend"; exit 1; }

echo "Application : http://localhost:4200   (Ctrl+C pour arrêter)"
trap 'exit 0' INT TERM
while true; do                                   # se reconnecte si le pod est recréé
    kubectl port-forward service/frontend 4200:80 || true
    sleep 2
done
