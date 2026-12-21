pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 120, unit: 'MINUTES')
    }

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser to run on')
        choice(name: 'SUITE', choices: ['post-deploy', 'product-api', 'smoke', 'regression', 'navigation', 'ui', 'api'], description: 'Which suite to run')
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
                        'post-deploy': '(@smoke or @product or @gifting) and not @otp and not @needslogin',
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

                    def uiCmd = "mvn test -Dsuite.file=testng.xml -Dbrowser=${params.BROWSER} -Dheadless=true ${dry} -Dcucumber.filter.tags=\"${tags}\""

                    if (params.SUITE == 'api') {
                        bat 'mvn test -Dsuite.file=testng-api.xml'
                    } else if (params.SUITE == 'product-api' || params.SUITE == 'post-deploy') {
                        catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                            bat uiCmd
                        }
                        bat 'xcopy /E /I /Y target\\surefire-reports target\\reports-ui'
                        bat 'mvn test -Dsuite.file=testng-api.xml'
                    } else {
                        bat uiCmd
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/**/*.png, target/links.txt, target/flaky-report.txt, target/surefire-reports/**, target/reports-ui/**', allowEmptyArchive: true
            junit testResults: 'target/surefire-reports/*.xml, target/reports-ui/*.xml', allowEmptyResults: true
        }
    }
}