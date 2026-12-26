pipeline {
    agent any

    environment {
        IMAGE_NAME = 'mulevenkatesh/urlshortener'
        PATH = "/Users/venkey/.docker/bin:${env.PATH}"
    }

    stages {
        stage('Build Maven') {
            steps {
                sh 'sh mvnw -B clean package -DskipTests'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t "$IMAGE_NAME:$BUILD_NUMBER" .'
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_TOKEN'
                )]) {
                    sh '''
                        echo "$DOCKER_TOKEN" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push "$IMAGE_NAME:$BUILD_NUMBER"
                    '''
                }
            }
        }
    }
}