// Cronos: develop valida; test y prod despliegan sobre edge/shared-db con bases de datos separadas
// (test -> cronos_test en /front-test2, prod -> cronos en /front2). Ningún ambiente se apaga al terminar.
def ramaActual() {
    def rama = env.BRANCH_NAME ?: env.GIT_BRANCH ?: ''
    return rama.replaceFirst(/^(origin|refs\/heads)\//, '')
}

def ambiente() {
    return ['test', 'prod'].contains(ramaActual()) ? ramaActual() : null
}

def composeFile() {
    return ambiente() == 'prod' ? 'docker-compose.prod.yml' : 'docker-compose.test.yml'
}

def proyectoCompose() {
    return ambiente() == 'prod' ? 'cronos' : 'cronos-test'
}

def rutaPublica() {
    return ambiente() == 'test' ? '/front-test2' : '/front2'
}

def tagImagen() {
    return ambiente() == 'prod' ? 'latest' : "test-${env.BUILD_NUMBER}"
}

pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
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
                    echo ambiente()
                        ? "Rama ${ramaActual()}: ambiente ${ambiente()}."
                        : "Rama ${ramaActual()}: validación de integración sin despliegue."
                }
            }
        }

        stage('Backend: pruebas unitarias') {
            when { expression { ambiente() == 'test' } }
            options { timeout(time: 8, unit: 'MINUTES') }
            steps {
                dir('backend') {
                    sh '''
                        chmod +x mvnw
                        docker run --rm \
                            --memory=640m \
                            --memory-swap=768m \
                            --cpus=1 \
                            -e MAVEN_OPTS="-Xms64m -Xmx256m -XX:MaxMetaspaceSize=256m -XX:ActiveProcessorCount=2" \
                            -v "$WORKSPACE/backend:/workspace" \
                            -v "$HOME/.m2:/root/.m2" \
                            -w /workspace \
                            maven:3.9-eclipse-temurin-21 \
                            ./mvnw -B -DforkCount=0 test
                    '''
                }
            }
        }

        stage('Frontend: lint y build') {
            steps {
                dir('frontend') {
                    sh 'npm ci --no-audit --no-fund'
                    sh 'npm run lint'
                    sh "VITE_BASE_PATH=${rutaPublica()}/ VITE_API_BASE_URL=${rutaPublica()}/api npm run build"
                }
            }
        }

        stage('Docker: construir imagenes') {
            when { expression { ambiente() != null } }
            steps {
                withCredentials([file(credentialsId: "cronos-${ambiente()}-env", variable: 'ENV_FILE')]) {
                    withEnv([
                        "COMPOSE_PROJECT_NAME=${proyectoCompose()}",
                        "COMPOSE_FILE=${composeFile()}",
                        "IMAGE_TAG=${tagImagen()}"
                    ]) {
                        sh '''
                            docker compose --parallel 1 \
                                --project-name "$COMPOSE_PROJECT_NAME" \
                                --file "$COMPOSE_FILE" \
                                --env-file "$ENV_FILE" \
                                build --pull
                        '''
                    }
                }
            }
        }

        stage('Compose: validar configuracion') {
            when { expression { ambiente() != null } }
            steps {
                withCredentials([file(credentialsId: "cronos-${ambiente()}-env", variable: 'ENV_FILE')]) {
                    withEnv([
                        "COMPOSE_PROJECT_NAME=${proyectoCompose()}",
                        "COMPOSE_FILE=${composeFile()}",
                        "IMAGE_TAG=${tagImagen()}"
                    ]) {
                        sh '''
                            docker compose \
                                --project-name "$COMPOSE_PROJECT_NAME" \
                                --file "$COMPOSE_FILE" \
                                --env-file "$ENV_FILE" \
                                config -q
                        '''
                    }
                }
            }
        }

        stage('Desplegar test') {
            when { expression { ambiente() == 'test' } }
            steps {
                withCredentials([file(credentialsId: 'cronos-test-env', variable: 'ENV_FILE')]) {
                    withEnv(["IMAGE_TAG=${tagImagen()}"]) {
                        sh '''
                            docker compose --project-name cronos-test \
                                --file docker-compose.test.yml \
                                --env-file "$ENV_FILE" \
                                up -d --no-build --remove-orphans --wait --wait-timeout 180
                        '''
                    }
                }
            }
        }

        stage('Smoke test HTTPS test') {
            when { expression { ambiente() == 'test' } }
            steps {
                sh '''
                    DOMAIN=proyectos-ec2.duckdns.org
                    for attempt in $(seq 1 30); do
                        page=$(curl -fsS --max-time 10 --resolve "$DOMAIN:443:127.0.0.1" \
                            "https://$DOMAIN/front-test2/" || true)
                        health=$(curl -fsS --max-time 10 --resolve "$DOMAIN:443:127.0.0.1" \
                            "https://$DOMAIN/front-test2/api/actuator/health" || true)
                        if [ -n "$page" ] && printf '%s' "$health" | grep -q '"UP"'; then
                            echo 'Cronos test responde por HTTPS en /front-test2.'
                            exit 0
                        fi
                        sleep 3
                    done
                    echo 'El smoke test HTTPS de Cronos test falló.' >&2
                    exit 1
                '''
            }
        }

        stage('Desplegar produccion') {
            when { expression { ambiente() == 'prod' } }
            steps {
                withCredentials([file(credentialsId: 'cronos-prod-env', variable: 'ENV_FILE')]) {
                    sh '''
                        docker compose --project-name cronos \
                            --file docker-compose.prod.yml \
                            --env-file "$ENV_FILE" \
                            up -d --no-build --remove-orphans --wait --wait-timeout 180
                        docker exec nginx nginx -s reload
                    '''
                }
            }
        }

        stage('Smoke test HTTPS produccion') {
            when { expression { ambiente() == 'prod' } }
            steps {
                sh '''
                    DOMAIN=proyectos-ec2.duckdns.org
                    for attempt in $(seq 1 15); do
                        page=$(curl -fsS --max-time 10 --resolve "$DOMAIN:443:127.0.0.1" \
                            "https://$DOMAIN/front2/" || true)
                        if [ -n "$page" ]; then
                            js=$(printf '%s\n' "$page" | awk -F '"' '/<script/{print $4; exit}')
                            css=$(printf '%s\n' "$page" | awk -F '"' '/rel="stylesheet"/{print $4; exit}')
                            health=$(curl -fsS --max-time 10 --resolve "$DOMAIN:443:127.0.0.1" \
                                "https://$DOMAIN/front2/api/actuator/health" || true)
                            if [ -n "$js" ] && [ -n "$css" ] && \
                                curl -fsS --max-time 10 --resolve "$DOMAIN:443:127.0.0.1" "https://$DOMAIN$js" >/dev/null \
                                && curl -fsS --max-time 10 --resolve "$DOMAIN:443:127.0.0.1" "https://$DOMAIN$css" >/dev/null \
                                && printf '%s' "$health" | grep -q '"UP"'; then
                                echo 'Cronos frontend, assets y API responden correctamente por HTTPS.'
                                exit 0
                            fi
                        fi
                        sleep 2
                    done
                    echo 'El smoke test HTTPS de Cronos falló.' >&2
                    exit 1
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
        }
        success {
            echo "Pipeline Cronos finalizado correctamente para ${ramaActual()}."
        }
        failure {
            script {
                if (ambiente() == 'test') {
                    withCredentials([file(credentialsId: 'cronos-test-env', variable: 'ENV_FILE')]) {
                        sh '''
                            docker compose --project-name cronos-test \
                                --file docker-compose.test.yml \
                                --env-file "$ENV_FILE" \
                                logs --tail=150 backend || true
                        '''
                    }
                }
            }
            echo "Pipeline Cronos falló para ${ramaActual()}; revisa las etapas anteriores."
        }
    }
}
