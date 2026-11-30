pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK21'
    }

    stages {
        stage('Checkout Git') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/elyessfar610-stack/Sfar-Elyes.git'
            }
        }

        stage('Build Maven') {
            steps {
                dir('backend') {
                    bat 'mvn clean package -DskipTests'
                }
            }
        }

                stage('Analyse SonarQube') {
                    steps {
                        dir('backend') {
                            withSonarQubeEnv('SonarQube') {
                                bat 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=sfar-elyes -Dsonar.projectName=Sfar-Elyes'
                            }
                        }
                    }
                }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: false
                }
            }
        }
    }
        stage('Docker Build') {
            steps {
                dir('backend') {
                     bat '"C:\\Program Files\\Docker\\Docker\\resources\\bin\\docker.exe" -H tcp://localhost:2375 build -t sfar-elyes-backend:%BUILD_NUMBER% -t sfar-elyes-backend:latest .'
                }
            }
        }