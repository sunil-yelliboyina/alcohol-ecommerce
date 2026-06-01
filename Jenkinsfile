pipeline {
    agent any

    environment {
        IMAGE_NAME   = 'liquorlux/alcohol-ecommerce'
        IMAGE_TAG    = "${env.BUILD_NUMBER}"
        SONAR_PROJECT = 'liquorlux-alcohol-ecommerce'
        SONAR_HOST_URL = 'http://localhost:9000'
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'chmod +x scripts/*.sh'
                sh './scripts/build.sh'
            }
        }

        stage('Test') {
            steps {
                sh './scripts/test.sh'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            export SONAR_PROJECT_KEY="${SONAR_PROJECT}"
                            ./scripts/sonar.sh
                        '''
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

        stage('Docker Build') {
            when {
                anyOf {
                    branch 'main'
                    branch 'master'
                }
            }
            steps {
                sh '''
                    export IMAGE_NAME="${IMAGE_NAME}"
                    export IMAGE_TAG="${IMAGE_TAG}"
                    ./scripts/docker-build.sh
                '''
            }
        }
    }

    post {
        success {
            echo "Pipeline succeeded — ${IMAGE_NAME}:${IMAGE_TAG}"
        }
        failure {
            echo 'Pipeline failed — check stage logs.'
        }
    }
}
