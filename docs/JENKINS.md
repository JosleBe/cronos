# Despliegue continuo con Jenkins

El repositorio está preparado para que Jenkins despliegue automáticamente mediante un webhook de GitHub.
El pipeline está definido en [`Jenkinsfile`](../Jenkinsfile) y solo despliega dos ramas:

| Rama   | Ambiente   | Credencial (Secret file) | Proyecto Docker | Puerto sugerido |
|--------|------------|--------------------------|-----------------|-----------------|
| `test` | Pruebas    | `cronos-test-env`        | `cronos-test`   | 8091            |
| `prod` | Producción | `cronos-prod-env`        | `cronos-prod`   | 8090            |

Cada ambiente usa su propio proyecto de Docker Compose, así que contenedores y volúmenes de datos
no se mezclan aunque estén en el mismo servidor.

## Flujo de ramas

| Rama      | Uso                                                                 |
|-----------|---------------------------------------------------------------------|
| `develop` | Integración del trabajo diario (features, fixes).                   |
| `test`    | Ambiente de pruebas. **Un push aquí despliega pruebas.**            |
| `prod`    | Producción. **Un push aquí despliega producción.**                  |
| `main`    | Rama por defecto: refleja la última versión liberada.               |

Flujo sugerido: `feature/*` → PR a `develop` → PR de `develop` a `test` (despliega pruebas)
→ PR de `test` a `prod` (despliega producción) → actualizar `main`.
Se recomienda proteger `prod` y `main` en GitHub (*Settings → Branches*) para exigir PR aprobado.

## Qué hace el pipeline

1. **Checkout** del commit que llegó por el webhook.
2. **Validar rama**: si no es `test` ni `prod`, termina sin desplegar.
3. **Preparar entorno**: copia la credencial `cronos-<ambiente>-env` (Secret file) como `.env`.
4. **Construir y probar**: `docker compose build`.
   - Backend: `mvn package` → compila y ejecuta las pruebas unitarias.
   - Frontend: `npm ci`, `npm run lint` y `npm run build`.
   - Si algo falla, el despliegue se detiene y el ambiente anterior sigue funcionando.
5. **Desplegar**: `docker compose up -d` (proyecto `cronos-<ambiente>`). Flyway aplica las migraciones pendientes.
6. **Verificar salud**: consulta `/api/actuator/health` a través de nginx hasta obtener `UP` (máx. 150 s).
7. **Limpieza**: borra el `.env` del workspace y elimina imágenes huérfanas.

## Requisitos del servidor de Jenkins

- Docker Engine con el plugin **Docker Compose v2** (`docker compose version`).
- El usuario `jenkins` debe poder ejecutar Docker (`sudo usermod -aG docker jenkins` y reiniciar Jenkins).
- Plugins: **Pipeline**, **Git**, **GitHub**, **Credentials Binding**.
- Jenkins accesible desde Internet (o desde GitHub) para recibir el webhook.

## Configuración paso a paso

### 1. Credenciales con las variables de entorno (una por ambiente)

1. Crea un archivo por ambiente basado en [`.env.example`](../.env.example), con valores distintos en cada uno:
   - `DB_PASSWORD`, `DB_ROOT_PASSWORD`: `openssl rand -base64 24`
   - `JWT_SECRET` (mínimo 32 caracteres): `openssl rand -base64 48`
   - `ADMIN_USERNAME` / `ADMIN_PASSWORD`: administrador inicial (solo se crea si la base no tiene usuarios)
   - `APP_PORT`: 8091 para test y 8090 para prod (o los que prefieras)
2. En Jenkins: *Manage Jenkins → Credentials → (global) → Add Credentials*, una vez por archivo:
   - **Kind:** Secret file
   - **File:** el archivo del ambiente
   - **ID:** `cronos-test-env` o `cronos-prod-env`
3. Borra los archivos locales. Las contraseñas solo viven en Jenkins.

### 2. Job

**Opción recomendada: Multibranch Pipeline.** *New Item* → `cronos` → **Multibranch Pipeline**,
fuente GitHub con la URL del repositorio y *Script Path* `Jenkinsfile`. Jenkins descubre todas las ramas,
y el `Jenkinsfile` solo despliega `test` y `prod`; las demás ejecutan el checkout y terminan.

**Alternativa: un Pipeline por ambiente** (`cronos-test` y `cronos-prod`), con estos datos:

1. *New Item* → nombre `cronos-test` (o `cronos-prod`) → **Pipeline**.
2. En *Build Triggers* marca **GitHub hook trigger for GITScm polling**.
3. En *Pipeline*:
   - **Definition:** Pipeline script from SCM
   - **SCM:** Git
   - **Repository URL:** URL del repositorio
   - **Branch Specifier:** `*/test` (o `*/prod`)
   - **Script Path:** `Jenkinsfile`
4. Guarda y ejecuta **Build Now** una vez (Jenkins registra el trigger en la primera ejecución).

### 3. Webhook en GitHub

En el repositorio: *Settings → Webhooks → Add webhook*.

- **Payload URL:** `https://<tu-jenkins>/github-webhook/` (con la barra final)
- **Content type:** `application/json`
- **Events:** *Just the push event*

GitHub enviará un ping; debe responder con un check verde.

## Seguridad de la aplicación

- La API exige un JWT (`Authorization: Bearer …`) en todas las rutas excepto `/api/auth/login` y `/api/actuator/health`.
- Roles: **Administrador** (todo, incluidos usuarios), **Operador** (alta, edición y simulación) y **Observador** (solo lectura).
- Tras el primer despliegue entra con `ADMIN_USERNAME` / `ADMIN_PASSWORD`, crea los usuarios necesarios
  y cambia la contraseña del administrador desde la sección *Usuarios*.

## Puertos

Solo se publica el frontend (nginx) en `APP_PORT` (por defecto `8090`).
MySQL y la API quedan dentro de la red interna de Docker; nginx redirige `/api` al backend.
