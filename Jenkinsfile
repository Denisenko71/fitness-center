pipeline {
    agent any

    parameters {
        choice(name: 'APP_ENV', choices: ['dev', 'test'], description: 'Выберите окружение')
    }

    tools {
        maven 'Maven-3.10'
        jdk 'JDK-21'
    }

    stages {
        stage('Build') {
            steps {
                bat 'mvn compile'
            }
        }

        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }

        stage('Config Check') {
            steps {
                withCredentials([string(credentialsId: 'fitness-secret-token', variable: 'APP_SECRET')]) {
                    echo "Проверка конфигурации для окружения: ${params.APP_ENV}"
                    bat "mvn exec:java \"-Dapp.config=config/${params.APP_ENV}.properties\" -Dapp.secretToken=%APP_SECRET% -Dexec.mainClass=com.fitness.Main"
                }
            }
        }

        stage('Project Information') {
            steps {
                echo '=== Информация о Maven-проекте ==='
                bat 'mvn help:evaluate -Dexpression=project.groupId -q -DforceStdout'
                bat 'mvn help:evaluate -Dexpression=project.version -q -DforceStdout'
                bat 'mvn help:evaluate -Dexpression=maven.compiler.source -q -DforceStdout'
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }
    }
}


