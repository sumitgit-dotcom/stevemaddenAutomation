pipeline {
    agent any

    tools {
        // Use the exact names from Manage Jenkins > Tools
        maven 'Maven'
        jdk 'JDK21'
    }

    options {
        timestamps()
        timeout(time: 120, unit: 'MINUTES')
    }

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox'], description: 'Browser to run on')
        choice(name: 'SUITE', choices: ['smoke', 'regression', 'navigation', 'ui'], description: 'Which suite to run')
        booleanParam(name: 'DRY_RUN', defaultValue: false, description: 'Only check that every step is defined, with no browser')
    }

    // Uncomment and set a date to schedule, then remove it after the run
    // triggers { cron('TZ=Asia/Kolkata\n30 18 11 12 *') }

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
                script {
                    def tagMap = [
                        'smoke'     : '@smoke and not @otp',
                        'regression': '(@smoke or @regression) and not @otp and not @needslogin',
                        'navigation': '@regression and @nav',
                        'ui'        : '@ui'
                    ]
                    def tags = tagMap[params.SUITE]
                    def dry = params.DRY_RUN ? '-Dcucumber.execution.dry-run=true' : ''
                    echo "Suite: ${params.SUITE} | Browser: ${params.BROWSER} | Dry run: ${params.DRY_RUN} | Tags: ${tags}"
                    bat "mvn test -Dbrowser=${params.BROWSER} -Dheadless=true ${dry} -Dcucumber.filter.tags=\"${tags}\""
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/**/*.png, target/links.txt, target/surefire-reports/**', allowEmptyArchive: true
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
        }
    }
}