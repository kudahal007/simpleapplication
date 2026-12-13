pipeline {
    agent any

    parameters {
        string(
            name: 'APP_PORT',
            defaultValue: '8081',
            description: 'Target host and container port for deployment'
        )
    }

    tools {
        maven 'Maven-3.10.2'
    }

    environment {
        APP_NAME = 'simple-application'
        DB_URL   = 'jdbc:mysql://host.docker.internal:3306/demo_db'
    }

    stages {
        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Build & Test (CI)') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'mysql-demo-db-creds',
                    usernameVariable: 'USER_NAME',
                    passwordVariable: 'PASSWORD'
                )]) {
                    // Use random port (0) during CI tests to prevent port conflicts on parallel builds
                    sh 'mvn clean package -DSERVER_PORT=0'
                }
            }
        }

        stage('3. Build Layered Docker Image') {
            steps {
                // Notice: No port is baked into the image build!
                sh "docker build -t ${APP_NAME}:${BUILD_NUMBER} -t ${APP_NAME}:latest ."
            }
        }

        stage('4. Deploy with Dynamic Port (CD)') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'mysql-demo-db-creds',
                    usernameVariable: 'USER_NAME',
                    passwordVariable: 'PASSWORD'
                )]) {
                    sh """
                        docker stop ${APP_NAME}-${params.APP_PORT} || true
                        docker rm ${APP_NAME}-${params.APP_PORT} || true

                        docker run -d \
                          --name ${APP_NAME}-${params.APP_PORT} \
                          --restart unless-stopped \
                          -p ${params.APP_PORT}:${params.APP_PORT} \
                          -e SERVER_PORT=${params.APP_PORT} \
                          -e DB_URL=${DB_URL} \
                          -e USER_NAME="\$USER_NAME" \
                          -e PASSWORD="\$PASSWORD" \
                          ${APP_NAME}:${BUILD_NUMBER}
                    """
                }
            }
        }

        stage('5. Health Check Verification') {
            steps {
                sh """
                    echo "Waiting for app to start on port ${params.APP_PORT}..."
                    sleep 10
                    curl -f http://docker.internal:${params.APP_PORT}/actuator/health || exit 1
                """
            }
        }
    }

    post {
        always {
            sh 'docker image prune -f || true'
        }
    }
}

