pipeline {
    // Chaque stage utilise son propre agent
    agent none

    stages {

        stage('Build Maven') {
            agent {
                docker {
                    image 'maven:3.9.11-eclipse-temurin-11-alpine'
                    args '-u root -v $HOME/.m2:/root/.m2'
                }
            }
            steps {
                sh "mvn clean package -DskipTests"
            }
        }

        stage('Unit Test') {
            agent {
                docker {
                    image 'maven:3.9.11-eclipse-temurin-11-alpine'
                    args '-u root -v $HOME/.m2:/root/.m2'
                }
            }
            steps {
                sh "mvn test"
            }
        }

        stage('Push to Docker Hub') {
            agent {
                docker {
                    image 'docker:25.0.3'
                    args '-u root -v /var/run/docker.sock:/var/run/docker.sock'
                }
            }
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub_credentials',
                        usernameVariable: 'DOCKER_HUB_USERNAME',
                        passwordVariable: 'DOCKER_HUB_PASSWORD'
                    )
                ]) {
                    sh "docker login -u $DOCKER_HUB_USERNAME -p $DOCKER_HUB_PASSWORD"
                    sh "docker build -t ngorseck/evalspringsecu:v$BUILD_NUMBER ."
                    sh "docker push ngorseck/evalspringsecu:v$BUILD_NUMBER"
                }
            }
        }

        stage('Deploy on Remote Server') {
            agent any
            steps {
                script {
                    input message: 'Voulez-vous déployer sur le serveur distant ?', ok: 'Déployer'

                    sh """
                        ssh -i /idrsa -o StrictHostKeyChecking=no user@remote.server.com '
                        docker pull ngorseck/evalspringsecu:v$BUILD_NUMBER &&
                        docker stop evalspringsecu || true &&
                        docker rm evalspringsecu || true &&
                        docker run -d --name evalspringsecu -p 8080:8080 ngorseck/evalspringsecu:v$BUILD_NUMBER
                        '
                    """
                }
            }
        }
    }

    post {
        success {
            echo "Pipeline build successfully"
        }
        failure {
            echo "Pipeline failed"
        }
    }
}
