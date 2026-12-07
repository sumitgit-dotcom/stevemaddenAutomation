pipeline {
    agent any

    tools {
        maven 'Maven3'   // name configured in Manage Jenkins > Tools
        jdk 'JDK17'      // name configured in Manage Jenkins > Tools
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile -U'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/cucumber-report.html, target/links.txt', allowEmptyArchive: true
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
        }
        success {
            echo 'Build and tests passed.'
        }
        failure {
            echo 'Build or tests failed. Check the console output.'
        }
    }
}