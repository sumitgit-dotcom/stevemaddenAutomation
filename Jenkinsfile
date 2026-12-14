pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 120, unit: 'MINUTES')
    }

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser to run on')
        choice(name: 'SUITE', choices: ['product-api', 'smoke', 'regression', 'navigation', 'ui', 'api'], description: 'Which suite to run')
        booleanParam(name: 'DRY_RUN', defaultValue: false, description: 'Only check that every step is defined, with no browser')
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
                script {
                    def tagMap = [
                        'smoke'      : '@smoke and not @otp',
                        'regression' : '(@smoke or @regression) and not @otp and not @needslogin',
                        'navigation' : '@regression and @nav',
                        'ui'         : '@ui',
                        'product-api': '@product',
                        'api'        : '@api'
                    ]
                    def tags = tagMap[params.SUITE]
                    def dry = params.DRY_RUN ? '-Dcucumber.execution.dry-run=true' : ''
                    echo "Suite: ${params.SUITE} | Browser: ${params.BROWSER} | Dry run: ${params.DRY_RUN} | Tags: ${tags}"

                    if (params.SUITE == 'api') {
                        bat 'mvn test -Dsuite.file=testng-api.xml'
                    } else if (params.SUITE == 'product-api') {
                        catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                            bat "mvn test -Dsuite.file=testng.xml -Dbrowser=${params.BROWSER} -Dheadless=true ${dry} -Dcucumber.filter.tags=\"${tags}\""
                        }
                        bat 'xcopy /E /I /Y target\\surefire-reports target\\reports-product'
                        bat 'mvn test -Dsuite.file=testng-api.xml'
                    } else {
                        bat "mvn test -Dsuite.file=testng.xml -Dbrowser=${params.BROWSER} -Dheadless=true ${dry} -Dcucumber.filter.tags=\"${tags}\""
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/**/*.png, target/links.txt, target/flaky-report.txt, target/surefire-reports/**, target/reports-product/**', allowEmptyArchive: true
            junit testResults: 'target/surefire-reports/*.xml, target/reports-product/*.xml', allowEmptyResults: true
        }
    }
}