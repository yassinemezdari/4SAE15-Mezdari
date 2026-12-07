pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    parameters {
        booleanParam(name: 'PUSH_DOCKERHUB', defaultValue: true,
                     description: 'Publier aussi les images sur Docker Hub (étape lente)')
    }
    triggers {
        githubPush()     // déclenchement automatique à chaque git push (webhook GitHub)
    }
    environment {
        // Registre Docker privé (atelier 4)
        REGISTRY         = 'localhost:5000'
        BACKEND_IMAGE    = 'backend-app'
        FRONTEND_IMAGE   = 'frontend-app'
        TAG              = 'latest'
        // Docker Hub (atelier 3 + nommage du projet : nomprenom-classe-nomProjet)
        DOCKERHUB_USER   = 'medyassinemez'
        DOCKERHUB_PREFIX = 'mezdarimedyassine-4sae15-gestionprojets'
        // Réseau Docker partagé par mysql, backend-app et frontend-app
        NETWORK          = 'devops-net'
    }

    stages {

        // ===================== Intégration continue =====================

        stage('Checkout GIT') {
            steps {
                git branch: 'main',
                    credentialsId: 'github-credentials',
                    url: 'https://github.com/yassinemezdari/4SAE15-Mezdari.git'
            }
        }

        stage('Build Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean compile'
                }
            }
        }

        stage('Tests unitaires') {
            steps {
                dir('backend') {
                    sh 'mvn test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        // ===================== Qualité du code (atelier 6) =====================

        stage('Analyse SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                            sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.token=$SONAR_TOKEN'
                        }
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn package -DskipTests'
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        // ===================== Docker (ateliers 3 et 4) =====================

        stage('Docker Build') {
            steps {
                sh 'docker build -t $BACKEND_IMAGE:$TAG backend'
                sh 'docker build -t $FRONTEND_IMAGE:$TAG frontend'
            }
        }

        stage('Docker Push - registre privé') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'registry-credentials',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh '''
                        echo "$REG_PASS" | docker login $REGISTRY -u "$REG_USER" --password-stdin
                        docker tag $BACKEND_IMAGE:$TAG  $REGISTRY/$BACKEND_IMAGE:$TAG
                        docker tag $FRONTEND_IMAGE:$TAG $REGISTRY/$FRONTEND_IMAGE:$TAG
                        docker push $REGISTRY/$BACKEND_IMAGE:$TAG
                        docker push $REGISTRY/$FRONTEND_IMAGE:$TAG
                    '''
                }
            }
        }

        stage('Docker Push - Docker Hub') {
            when {
                expression { params.PUSH_DOCKERHUB }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'HUB_USER',
                                                  passwordVariable: 'HUB_PASS')]) {
                    sh '''
                        echo "$HUB_PASS" | docker login -u "$HUB_USER" --password-stdin
                        docker tag $BACKEND_IMAGE:$TAG  $DOCKERHUB_USER/$DOCKERHUB_PREFIX-backend:$TAG
                        docker tag $FRONTEND_IMAGE:$TAG $DOCKERHUB_USER/$DOCKERHUB_PREFIX-frontend:$TAG
                    '''
                    retry(3) {
                        sh 'docker push $DOCKERHUB_USER/$DOCKERHUB_PREFIX-backend:$TAG'
                    }
                    retry(3) {
                        sh 'docker push $DOCKERHUB_USER/$DOCKERHUB_PREFIX-frontend:$TAG'
                    }
                }
            }
        }

        // ===================== Déploiement continu (atelier 4) =====================

        stage('Déploiement MySQL') {
            steps {
                sh '''
                    # Nettoyage des anciens conteneurs de l'atelier 3 (libère les ports 4200 / 8089 / 3307)
                    docker rm -f gestion-frontend gestion-backend gestion-mysql 2>/dev/null || true

                    docker network inspect $NETWORK >/dev/null 2>&1 || docker network create $NETWORK

                    if [ -n "$(docker ps -q -f name=^mysql$)" ]; then
                        echo "Le conteneur mysql tourne déjà"
                    elif [ -n "$(docker ps -aq -f name=^mysql$)" ]; then
                        docker start mysql
                    else
                        docker run -d --name mysql \
                            --network $NETWORK \
                            -e MYSQL_ROOT_PASSWORD=root \
                            -e MYSQL_DATABASE=gestion_db \
                            -v mysql-backend-data:/var/lib/mysql \
                            mysql:8.0
                    fi
                    docker network connect $NETWORK mysql 2>/dev/null || true

                    echo "Attente du démarrage de MySQL..."
                    for i in $(seq 1 30); do
                        docker exec mysql mysqladmin ping -h localhost -proot --silent && break
                        sleep 5
                    done
                '''
            }
        }

        stage('Déploiement backend-app') {
            steps {
                sh '''
                    docker rm -f backend-app 2>/dev/null || true
                    docker pull $REGISTRY/$BACKEND_IMAGE:$TAG
                    docker run -d --name backend-app \
                        --network $NETWORK --network-alias backend \
                        -p 8089:8080 \
                        --restart on-failure \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/gestion_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $REGISTRY/$BACKEND_IMAGE:$TAG
                '''
            }
        }

        stage('Déploiement frontend') {
            steps {
                sh '''
                    docker rm -f frontend-app 2>/dev/null || true
                    docker pull $REGISTRY/$FRONTEND_IMAGE:$TAG
                    docker run -d --name frontend-app \
                        --network $NETWORK \
                        -p 4200:80 \
                        --restart on-failure \
                        $REGISTRY/$FRONTEND_IMAGE:$TAG
                '''
            }
        }

        stage('Vérification') {
            steps {
                sh '''
                    echo "Attente du démarrage du backend..."
                    for i in $(seq 1 60); do
                        docker logs backend-app 2>&1 | grep -q "Started BackendApplication" && break
                        sleep 5
                    done

                    docker ps
                    docker logs backend-app --tail 30

                    docker logs backend-app 2>&1 | grep -q "Started BackendApplication"
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout $REGISTRY || true'
            sh 'docker logout || true'
        }
    }
}
