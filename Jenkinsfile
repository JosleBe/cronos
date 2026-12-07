// Pipeline de despliegue automático de Cronos.
// Se dispara con el webhook de GitHub. Solo despliegan las ramas:
//   test -> ambiente de pruebas    (credencial "cronos-test-env")
//   prod -> ambiente de producción (credencial "cronos-prod-env")
// Las credenciales llegan desde Jenkins (Secret file), nunca desde el repositorio.

def ramaActual() {
    def rama = env.BRANCH_NAME ?: env.GIT_BRANCH ?: ''
    return rama.replaceFirst(/^(origin|refs\/heads)\//, '')
}

def ambiente() {
    return ['test', 'prod'].contains(ramaActual()) ? ramaActual() : null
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

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Validar rama') {
            steps {
                script {
                    if (ambiente()) {
                        echo "Rama '${ramaActual()}': se desplegará el ambiente ${ambiente()}."
                    } else {
                        echo "Rama '${ramaActual()}' sin despliegue configurado: se omiten los demás pasos."
                    }
                }
            }
        }

        stage('Preparar entorno') {
            when { expression { ambiente() != null } }
            steps {
                withCredentials([file(credentialsId: "cronos-${ambiente()}-env", variable: 'ENV_FILE')]) {
                    sh 'cp "$ENV_FILE" .env && chmod 600 .env'
                }
            }
        }

        stage('Construir y probar') {
            when { expression { ambiente() != null } }
            environment {
                COMPOSE_PROJECT_NAME = "cronos-${ambiente()}"
                IMAGE_TAG = "${ambiente()}-${env.BUILD_NUMBER}"
            }
            steps {
                // Backend: mvn package (incluye pruebas). Frontend: npm ci + lint + build.
                sh 'docker compose build --pull'
            }
        }

        stage('Desplegar') {
            when { expression { ambiente() != null } }
            environment {
                COMPOSE_PROJECT_NAME = "cronos-${ambiente()}"
                IMAGE_TAG = "${ambiente()}-${env.BUILD_NUMBER}"
            }
            steps {
                sh 'docker compose up -d --remove-orphans'
            }
        }

        stage('Verificar salud') {
            when { expression { ambiente() != null } }
            environment {
                COMPOSE_PROJECT_NAME = "cronos-${ambiente()}"
            }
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
                if (ambiente() && fileExists('.env')) {
                    withEnv(["COMPOSE_PROJECT_NAME=cronos-${ambiente()}"]) {
                        sh 'docker compose logs --tail=150 backend || true'
                    }
                }
            }
        }
        success {
            script {
                if (ambiente()) {
                    sh 'docker image prune -f || true'
                }
            }
        }
        cleanup {
            sh 'rm -f .env'
        }
    }
}
