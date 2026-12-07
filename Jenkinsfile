pipeline {
    agent any

    tools {
        maven 'mvn'
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox'], description: 'Browser to run on')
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
                bat "mvn test -Dbrowser=${params.BROWSER} -Dheadless=true -Dcucumber.filter.name=\"Print\""
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/cucumber-report.html, target/links.txt', allowEmptyArchive: true
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
        }
    }
}
