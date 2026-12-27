#!/usr/bin/env bash
# À lancer UNE fois dans la VM Vagrant (utilisateur vagrant) ; peut être relancé sans danger.
# Prérequis : docker, kubectl et minikube installés.
set -euo pipefail

# Cluster de l'atelier 7 + port 30080 publié : application sur http://192.168.33.10:30080
minikube start --driver=docker --cpus=2 --memory=2048 --disk-size=20g --ports=30080:30080

# Accès au cluster pour Jenkins. On utilise l'IP du noeud (fixe) et non 127.0.0.1:<port>,
# car ce port change à chaque redémarrage de Minikube.
sudo install -d -o jenkins -g jenkins -m 700 /var/lib/jenkins/.kube
kubectl config view --minify --flatten --context=minikube \
    | sed "s#server: .*#server: https://$(minikube ip):8443#" \
    | sudo tee /var/lib/jenkins/.kube/config >/dev/null
sudo chown jenkins:jenkins /var/lib/jenkins/.kube/config
sudo chmod 600 /var/lib/jenkins/.kube/config

# Démarrage automatique du cluster avec la VM
sudo tee /etc/systemd/system/minikube.service >/dev/null <<UNIT
[Unit]
Description=Cluster Minikube
After=docker.service network-online.target
Requires=docker.service

[Service]
Type=oneshot
RemainAfterExit=yes
User=$USER
ExecStart=/usr/local/bin/minikube start
ExecStop=/usr/local/bin/minikube stop
TimeoutStartSec=600

[Install]
WantedBy=multi-user.target
UNIT
sudo systemctl daemon-reload
sudo systemctl enable minikube.service

sudo -u jenkins -H kubectl get nodes
