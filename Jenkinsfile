pipeline {
    agent any

    tools {
        // Must match the exact Name in Manage Jenkins > Tools
        maven 'Maven-3.10.2'
    }

    environment {
        SERVER_PORT = '8081'
        // Points Docker Jenkins to MySQL running on your host machine (Mac/Windows)
        DB_URL      = 'jdbc:mysql://host.docker.internal:3306/demo_db'
        // Loads the credential created in Step 1
        DB_CREDS    = credentials('mysql-demo-db-creds')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            environment {
                USER_NAME = "${env.DB_CREDS_USR}"
                PASSWORD  = "${env.DB_CREDS_PSW}"
            }
            steps {
                sh 'mvn clean package'
            }
        }
    }

    post {
        success {
            // Saves the compiled JAR file in Jenkins after a green build
            archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
        }
    }
}
