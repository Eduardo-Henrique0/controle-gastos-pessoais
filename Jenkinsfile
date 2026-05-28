pipeline {
    agent any

    tools {
        maven 'Maven 3.9'
        jdk   'JDK 17'
    }

    environment {
        APP_NAME    = 'controle-gastos'
        APP_VERSION = '1.0.0'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Clonando repositório...'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Compilando o projeto...'
                sh 'mvn clean compile -q'
            }
        }

        stage('Testes') {
            steps {
                echo 'Executando testes unitários...'
                sh 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Empacotar JAR') {
            steps {
                echo 'Gerando JAR executável...'
                sh 'mvn package -DskipTests'
            }
        }

        stage('Gerar Instalador') {
            steps {
                echo 'Criando instalador ZIP...'
                sh '''
                    mkdir -p instalador
                    cp target/controle-gastos.jar instalador/
                    cp README.md instalador/
                    cat > instalador/executar.bat << EOF
@echo off
java -jar controle-gastos.jar
pause
EOF
                    cat > instalador/executar.sh << EOF
#!/bin/bash
java -jar controle-gastos.jar
EOF
                    chmod +x instalador/executar.sh
                    zip -r controle-gastos-instalador.zip instalador/
                    echo "Instalador gerado: controle-gastos-instalador.zip"
                '''
            }
        }

        stage('Arquivar Artefatos') {
            steps {
                archiveArtifacts artifacts: 'controle-gastos-instalador.zip', fingerprint: true
                echo "Instalador disponível nos artefatos do build."
            }
        }
    }

    post {
        success {
            echo "Pipeline finalizada com sucesso! Instalador gerado."
        }
        failure {
            echo "Pipeline falhou. Verifique os logs acima."
        }
        always {
            cleanWs()
        }
    }
}
