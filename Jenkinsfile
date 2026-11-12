pipeline {
    agent any

    environment {
        // Jenkins runs on this Mac: use JDK 17 and Homebrew's Maven.
        JAVA_HOME = '/opt/homebrew/opt/openjdk@17'
        PATH = "/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:${env.PATH}"
    }

    triggers {
        // Check the Git repository every minute; a new commit starts a build.
        pollSCM('* * * * *')
    }

    stages {
        // CI enhancement: the JUnit tests run first, so a broken change never gets packaged.
        stage('Test') {
            steps {
                sh 'mvn -B clean test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B package -DskipTests'
            }
        }

        // Post-build action: keep the JAR with the build record.
        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'target/qr-code-api.jar', fingerprint: true
            }
        }
    }
}
