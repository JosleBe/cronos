// Pipeline de despliegue automático de Cronos.
// Se dispara con el webhook de GitHub al hacer push a la rama "test".
// Las credenciales llegan desde Jenkins (Secret file "cronos-test-env"), nunca desde el repositorio.

def esRamaTest() {
    def rama = env.BRANCH_NAME ?: env.GIT_BRANCH ?: ''
    return rama == 'test' || rama.endsWith('/test')
}

pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    triggers {
        githubPush()
    }

    environment {
        COMPOSE_PROJECT_NAME = 'cronos-test'
        IMAGE_TAG = "${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Validar rama') {
            when { not { expression { esRamaTest() } } }
            steps {
                echo "La rama no es 'test': se omite el despliegue."
            }
        }

        stage('Preparar entorno') {
            when { expression { esRamaTest() } }
            steps {
                withCredentials([file(credentialsId: 'cronos-test-env', variable: 'ENV_FILE')]) {
                    sh 'cp "$ENV_FILE" .env && chmod 600 .env'
                }
            }
        }

        stage('Construir y probar') {
            when { expression { esRamaTest() } }
            steps {
                // Backend: mvn package (incluye pruebas). Frontend: npm ci + lint + build.
                sh 'docker compose build --pull'
            }
        }

        stage('Desplegar') {
            when { expression { esRamaTest() } }
            steps {
                sh 'docker compose up -d --remove-orphans'
            }
        }

        stage('Verificar salud') {
            when { expression { esRamaTest() } }
            steps {
                sh '''
                    for i in $(seq 1 30); do
                      if docker compose exec -T frontend wget -qO- http://127.0.0.1/api/actuator/health | grep -q '"UP"'; then
                        echo "Cronos está arriba."
                        exit 0
                      fi
                      echo "Esperando a la API ($i/30)..."
                      sleep 5
                    done
                    echo "La API no respondió a tiempo."
                    exit 1
                '''
            }
        }
    }

    post {
        failure {
            script {
                if (esRamaTest() && fileExists('.env')) {
                    sh 'docker compose logs --tail=150 backend || true'
                }
            }
        }
        success {
            script {
                if (esRamaTest()) {
                    sh 'docker image prune -f || true'
                }
            }
        }
        cleanup {
            sh 'rm -f .env'
        }
    }
}
