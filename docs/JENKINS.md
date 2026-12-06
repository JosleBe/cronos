# Despliegue continuo con Jenkins

El repositorio está preparado para que Jenkins despliegue automáticamente **cada push a la rama `test`**
mediante un webhook de GitHub. El pipeline está definido en [`Jenkinsfile`](../Jenkinsfile).

## Flujo de ramas

| Rama      | Uso                                                                 |
|-----------|---------------------------------------------------------------------|
| `develop` | Integración del trabajo diario (features, fixes).                   |
| `test`    | Ambiente de pruebas. **Un push aquí dispara el despliegue en Jenkins.** |
| `main`    | Versión estable / producción.                                       |

Flujo sugerido: `feature/*` → PR a `develop` → PR de `develop` a `test` (despliega) → PR de `test` a `main`.

## Qué hace el pipeline

1. **Checkout** del commit que llegó por el webhook.
2. **Validar rama**: si no es `test`, termina sin desplegar.
3. **Preparar entorno**: copia la credencial `cronos-test-env` (Secret file) como `.env`.
4. **Construir y probar**: `docker compose build`.
   - Backend: `mvn package` → compila y ejecuta las pruebas unitarias.
   - Frontend: `npm ci`, `npm run lint` y `npm run build`.
   - Si algo falla, el despliegue se detiene y el ambiente anterior sigue funcionando.
5. **Desplegar**: `docker compose up -d` (proyecto `cronos-test`). Flyway aplica las migraciones pendientes.
6. **Verificar salud**: consulta `/api/actuator/health` a través de nginx hasta obtener `UP` (máx. 150 s).
7. **Limpieza**: borra el `.env` del workspace y elimina imágenes huérfanas.

## Requisitos del servidor de Jenkins

- Docker Engine con el plugin **Docker Compose v2** (`docker compose version`).
- El usuario `jenkins` debe poder ejecutar Docker (`sudo usermod -aG docker jenkins` y reiniciar Jenkins).
- Plugins: **Pipeline**, **Git**, **GitHub**, **Credentials Binding**.
- Jenkins accesible desde Internet (o desde GitHub) para recibir el webhook.

## Configuración paso a paso

### 1. Credencial con las variables de entorno

1. Crea un archivo local basado en [`.env.example`](../.env.example) con contraseñas reales.
2. En Jenkins: *Manage Jenkins → Credentials → (global) → Add Credentials*.
   - **Kind:** Secret file
   - **File:** el archivo `.env` que creaste
   - **ID:** `cronos-test-env`
3. Borra el archivo local. Las contraseñas solo viven en Jenkins.

### 2. Job de Pipeline

1. *New Item* → nombre `cronos-test` → **Pipeline**.
2. En *Build Triggers* marca **GitHub hook trigger for GITScm polling**.
3. En *Pipeline*:
   - **Definition:** Pipeline script from SCM
   - **SCM:** Git
   - **Repository URL:** URL del repositorio
   - **Branch Specifier:** `*/test`
   - **Script Path:** `Jenkinsfile`
4. Guarda y ejecuta **Build Now** una vez (Jenkins registra el trigger en la primera ejecución).

> También funciona como *Multibranch Pipeline*: el `Jenkinsfile` solo despliega cuando la rama es `test`.

### 3. Webhook en GitHub

En el repositorio: *Settings → Webhooks → Add webhook*.

- **Payload URL:** `https://<tu-jenkins>/github-webhook/` (con la barra final)
- **Content type:** `application/json`
- **Events:** *Just the push event*

GitHub enviará un ping; debe responder con un check verde.

## Puertos

Solo se publica el frontend (nginx) en `APP_PORT` (por defecto `8090`).
MySQL y la API quedan dentro de la red interna de Docker; nginx redirige `/api` al backend.
