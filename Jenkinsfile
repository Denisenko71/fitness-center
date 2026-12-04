pipeline {
    agent any

    parameters {
        choice(name: 'APP_ENV', choices: ['dev', 'test'], description: 'Выберите окружение для деплоя')
    }

    tools {
        maven 'Maven-3.10'
        jdk 'JDK-21'
    }

    environment {
        DEPLOY_DIR = 'C:\\JenkinsDeploy\\FitnessCenter'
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

        stage('Deploy') {
            steps {
                bat """
                    if not exist "%DEPLOY_DIR%" mkdir "%DEPLOY_DIR%"
                    if not exist "%DEPLOY_DIR%\\config" mkdir "%DEPLOY_DIR%\\config"
                    if not exist "%DEPLOY_DIR%\\backup" mkdir "%DEPLOY_DIR%\\backup"

                    REM Проверка наличия артефакта
                    if not exist "target\\fitness-center-1.0-SNAPSHOT.jar" exit /b 1

                    REM Бэкап старой версии
                    if exist "%DEPLOY_DIR%\\application.jar" (
                        copy /Y "%DEPLOY_DIR%\\application.jar" "%DEPLOY_DIR%\\backup\\previous-application.jar"
                    )

                    REM Копирование JAR и конфигов
                    copy /Y "target\\fitness-center-1.0-SNAPSHOT.jar" "%DEPLOY_DIR%\\application.jar"
                    copy /Y "config\\dev.properties" "%DEPLOY_DIR%\\config\\dev.properties"
                    copy /Y "config\\test.properties" "%DEPLOY_DIR%\\config\\test.properties"
                """
            }
        }

        stage('Run and Verify') {
            steps {
                script {
                    def envName = params.APP_ENV ?: 'dev'
                    echo "Запуск приложения с окружением: ${envName}"

                    def exitCode = bat(
                        script: "java -Dapp.config=\"${DEPLOY_DIR}\\config\\${envName}.properties\" -jar \"${DEPLOY_DIR}\\application.jar\"",
                        returnStatus: true
                    )

                    if (exitCode != 0) {
                        error("Приложение завершилось с ошибкой, код: ${exitCode}")
                    }
                    echo "Приложение успешно запущено и завершило работу."
                }
            }
        }
    }
}

