/*
 * Jenkinsfile — Declarative Pipeline for AI Self-Healing Framework
 *
 * WHAT IS A JENKINSFILE?
 * It defines your entire CI/CD pipeline as CODE stored in your repo.
 * When Jenkins detects a change in your repo, it reads this file and
 * executes the stages automatically.
 *
 * PIPELINE STAGES:
 * 1. Checkout       → Pull latest code from Git
 * 2. Build          → Compile Java code
 * 3. Test           → Run Selenium tests (headless Chrome)
 * 4. Publish Report → Show Extent Report in Jenkins UI
 * 5. Notify         → Email/Slack notification on pass or fail
 *
 * HOW TO USE IN JENKINS:
 * 1. Install Jenkins + plugins: Git, Maven, HTML Publisher, Pipeline
 * 2. New Item → Pipeline → "Pipeline script from SCM"
 * 3. Point to your Git repo
 * 4. Jenkins reads this Jenkinsfile automatically
 * 5. Add CLAUDE_API_KEY as a Jenkins credential (Secret Text)
 */

pipeline {

    // agent any = run on any available Jenkins build agent (node)
    agent any

    // ─── TOOLS ────────────────────────────────────────────────────────────────
    // Tell Jenkins which Maven and JDK version to use
    // These must be configured in: Jenkins → Manage Jenkins → Global Tool Config
    tools {
        maven 'Maven-3.9'   // Name you gave Maven in Jenkins global tools
        jdk   'JDK-17'      // Name you gave JDK in Jenkins global tools
    }

    // ─── PARAMETERS ───────────────────────────────────────────────────────────
    // Parameters let you customize a run WITHOUT changing code.
    // In Jenkins UI: "Build with Parameters" shows these as a form.
    parameters {
        choice(
            name: 'BROWSER',
            choices: ['chrome', 'firefox'],
            description: 'Browser to run tests on'
        )
        choice(
            name: 'TEST_SUITE',
            choices: ['All Tests', 'Smoke Only', 'AI Healing Demo'],
            description: 'Which test suite to run'
        )
        booleanParam(
            name: 'SEND_EMAIL',
            defaultValue: true,
            description: 'Send email notification after test run?'
        )
    }

    // ─── ENVIRONMENT VARIABLES ────────────────────────────────────────────────
    // env vars available to ALL stages
    environment {
        // withCredentials pulls the API key from Jenkins Credentials Store
        // Never hardcode API keys! Store them in Jenkins as "Secret Text"
        CLAUDE_API_KEY = credentials('claude-api-key-secret')  // Jenkins credential ID

        // Always run headless in Jenkins — no display available on CI server
        HEADLESS = 'true'

        // Report output path
        REPORT_PATH = 'reports/TestReport.html'

        // Maven options: -ea = enable assertions, -B = batch mode (no color codes)
        MAVEN_OPTS = '-ea -B'
    }

    // ─── PIPELINE OPTIONS ─────────────────────────────────────────────────────
    options {
        // If a build runs more than 30 minutes, kill it (prevents hung builds)
        timeout(time: 30, unit: 'MINUTES')

        // Keep only last 10 build records (saves disk space)
        buildDiscarder(logRotator(numToKeepStr: '10'))

        // Add timestamps to console output — helpful for debugging slow steps
        timestamps()

        // Don't allow concurrent builds of the same job (tests would conflict)
        disableConcurrentBuilds()
    }

    // ─── STAGES ───────────────────────────────────────────────────────────────
    stages {

        // STAGE 1: Checkout
        stage('📥 Checkout') {
            steps {
                echo '============================================'
                echo '  Checking out code from Git repository...'
                echo '============================================'

                // checkout scm = use the SCM configured in the Jenkins job
                checkout scm

                // Print info about the checkout
                sh 'echo "Branch: $(git branch --show-current)"'
                sh 'echo "Commit: $(git log -1 --oneline)"'
            }
        }

        // STAGE 2: Build (Compile)
        stage('🔨 Build') {
            steps {
                echo '============================================'
                echo '  Compiling Java source code...'
                echo '============================================'

                // mvn compile = compile only, don't run tests yet
                // -B = batch mode (cleaner output in Jenkins logs)
                sh 'mvn compile -B'
            }
        }

        // STAGE 3: Run Tests
        stage('🧪 Run Tests') {
            steps {
                echo '============================================'
                echo "  Running tests on: ${params.BROWSER}"
                echo "  Suite: ${params.TEST_SUITE}"
                echo "  Headless: ${env.HEADLESS}"
                echo '============================================'

                // Determine which testng.xml to use based on parameter
                script {
                    def suiteFile = 'testng.xml' // default: all tests
                    if (params.TEST_SUITE == 'Smoke Only') {
                        suiteFile = 'testng-smoke.xml'
                    } else if (params.TEST_SUITE == 'AI Healing Demo') {
                        suiteFile = 'testng-healing.xml'
                    }

                    // Run Maven test with all our parameters
                    // -D flags pass values as System.getProperty() in Java code
                    sh """
                        mvn test -B \\
                            -Dbrowser=${params.BROWSER} \\
                            -Dheadless=${env.HEADLESS} \\
                            -Dsurefire.suiteXmlFiles=${suiteFile}
                    """
                }
            }

            // Post-stage: runs after this stage regardless of pass/fail
            post {
                always {
                    // Publish TestNG results to Jenkins
                    // This creates the "Test Results" graph in Jenkins job
                    publishTestResults testResultsPattern: 'target/surefire-reports/*.xml'
                }
            }
        }

        // STAGE 4: Publish HTML Report
        stage('📊 Publish Report') {
            steps {
                echo '============================================'
                echo '  Publishing Extent HTML Report...'
                echo '============================================'

                // HTML Publisher plugin shows the report in Jenkins UI
                // Jenkins → Build → "Extent Test Report" tab
                publishHTML(target: [
                    allowMissing         : false,
                    alwaysLinkToLastBuild: true,
                    keepAll              : true,
                    reportDir            : 'reports',
                    reportFiles          : 'TestReport.html',
                    reportName           : '🤖 AI Self-Healing Test Report',
                    reportTitles         : 'AI Test Report'
                ])
            }
        }
    }

    // ─── POST PIPELINE ────────────────────────────────────────────────────────
    // These run AFTER all stages, based on build result
    post {

        success {
            echo '✅ ✅ ✅ ALL TESTS PASSED! ✅ ✅ ✅'

            script {
                if (params.SEND_EMAIL) {
                    emailext(
                        subject: "✅ PASSED: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                        body: """
                            <h2>✅ Test Run PASSED</h2>
                            <table>
                                <tr><td><b>Job:</b></td><td>${env.JOB_NAME}</td></tr>
                                <tr><td><b>Build #:</b></td><td>${env.BUILD_NUMBER}</td></tr>
                                <tr><td><b>Browser:</b></td><td>${params.BROWSER}</td></tr>
                                <tr><td><b>Suite:</b></td><td>${params.TEST_SUITE}</td></tr>
                                <tr><td><b>Duration:</b></td><td>${currentBuild.durationString}</td></tr>
                            </table>
                            <p><a href="${env.BUILD_URL}AI_Self-Healing_Test_Report/">
                                📊 View Full Test Report
                            </a></p>
                        """,
                        mimeType: 'text/html',
                        to: '${DEFAULT_RECIPIENTS}'
                    )
                }
            }
        }

        failure {
            echo '❌ ❌ ❌ TESTS FAILED! ❌ ❌ ❌'

            script {
                if (params.SEND_EMAIL) {
                    emailext(
                        subject: "❌ FAILED: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                        body: """
                            <h2>❌ Test Run FAILED</h2>
                            <table>
                                <tr><td><b>Job:</b></td><td>${env.JOB_NAME}</td></tr>
                                <tr><td><b>Build #:</b></td><td>${env.BUILD_NUMBER}</td></tr>
                                <tr><td><b>Browser:</b></td><td>${params.BROWSER}</td></tr>
                            </table>
                            <p><a href="${env.BUILD_URL}console">📋 View Console Log</a></p>
                            <p><a href="${env.BUILD_URL}AI_Self-Healing_Test_Report/">📊 View Test Report</a></p>
                        """,
                        mimeType: 'text/html',
                        to: '${DEFAULT_RECIPIENTS}'
                    )
                }
            }
        }

        always {
            // Clean workspace after build to save disk space
            // Comment this out if you want to inspect files after a failed build
            cleanWs()
        }
    }
}
