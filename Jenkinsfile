pipeline {
    agent any

    parameters {
        string(
            name: 'APP_PORT',
            defaultValue: '8082', // Isolated port for feature branches (keeps 8081 free for main)
            description: 'Target host and container port for feature branch deployment'
        )
    }

    tools {
        maven 'Maven-3.10.2'
    }

    environment {
        APP_NAME       = 'simple-application'
        DB_URL         = 'jdbc:mysql://host.docker.internal:3306/demo_db'
        SAFE_BRANCH    = "${env.BRANCH_NAME.replaceAll('[^a-zA-Z0-9]', '-').toLowerCase()}"
        IMAGE_TAG      = "${SAFE_BRANCH}-${BUILD_NUMBER}"
        CONTAINER_NAME = "${APP_NAME}-${SAFE_BRANCH}-${params.APP_PORT}"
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
                    sh 'mvn clean package -DSERVER_PORT=0'
                }
            }
        }

        stage('3. Build Layered Docker Image') {
            steps {
                sh "docker build -t ${APP_NAME}:${IMAGE_TAG} ."
            }
        }

//         stage('4. Deploy Feature Container (CD)') {
//             steps {
//                 withCredentials([usernamePassword(
//                     credentialsId: 'mysql-demo-db-creds',
//                     usernameVariable: 'USER_NAME',
//                     passwordVariable: 'PASSWORD'
//                 )]) {
//                     sh """
//                         docker stop ${CONTAINER_NAME} || true
//                         docker rm ${CONTAINER_NAME} || true
//
//                         docker run -d \
//                           --name ${CONTAINER_NAME} \
//                           --restart unless-stopped \
//                           -p ${params.APP_PORT}:${params.APP_PORT} \
//                           -e SERVER_PORT=${params.APP_PORT} \
//                           -e DB_URL=${DB_URL} \
//                           -e USER_NAME="\$USER_NAME" \
//                           -e PASSWORD="\$PASSWORD" \
//                           ${APP_NAME}:${IMAGE_TAG}
//                     """
//                 }
//             }
//         }

//         stage('5. Health Check Verification') {
//             steps {
//                 sh """
//                     echo "Waiting for feature app to start on port ${params.APP_PORT}..."
//                     # Polls /v3/api-docs (provided by springdoc-openapi in pom.xml) for up to 30s
//                     curl --fail --silent --retry 6 --retry-delay 5 --retry-all-errors \
//                       http://docker.internal:${params.APP_PORT}/v3/api-docs > /dev/null || exit 1
//                     echo "Application is up and responding!"
//                 """
//             }
//         }
    }

    post {
        always {
            sh 'docker image prune -f || true'
        }
    }
}
