# Despliegue continuo con Jenkins

El repositorio está preparado para que Jenkins despliegue automáticamente mediante un webhook de GitHub.
El pipeline está definido en [`Jenkinsfile`](../Jenkinsfile) y solo despliega dos ramas:

| Rama   | Ambiente   | Credencial (Secret file) | Compose | Proyecto Docker |
|--------|------------|--------------------------|---------|-----------------|
| `test` | Pruebas    | `cronos-test-env`        | `docker-compose.test.yml` | `cronos-test` |
| `prod` | Producción | `cronos-prod-env`        | `docker-compose.prod.yml` | `cronos` |

Test tiene una base MySQL aislada y efímera que Jenkins elimina al finalizar el job.
Producción usa `shared-mysql`. Ambos Compose usan solamente `expose`; no publican
puertos de aplicación en el host.

## Flujo de ramas

| Rama      | Uso                                                                 |
|-----------|---------------------------------------------------------------------|
| `develop` | Integración del trabajo diario (features, fixes).                   |
| `test`    | Ambiente de pruebas. **Un push aquí despliega pruebas.**            |
| `prod`    | Producción. **Un push aquí despliega producción.**                  |
| `main`    | Rama por defecto: refleja la última versión liberada.               |

Flujo: `main` (inicial) → `develop` → PR a `test` (despliega pruebas)
→ PR de `test` a `prod` (despliega producción). `main` no se vuelve a usar como ambiente.
Se recomienda proteger `prod` y `main` en GitHub (*Settings → Branches*) para exigir PR aprobado.

## Qué hace el pipeline

1. **Checkout** del commit que llegó por el webhook.
2. **Validar rama**: si no es `test` ni `prod`, termina sin desplegar.
3. **Preparar entorno**: copia la credencial `cronos-<ambiente>-env` (Secret file) como `.env`.
4. **Construir y probar**: `docker compose build`.
   - Backend: `mvn package` → compila y ejecuta las pruebas unitarias.
   - Frontend: `npm ci`, `npm run lint` y `npm run build`.
   - Si algo falla, el despliegue se detiene y el ambiente anterior sigue funcionando.
5. **Desplegar**: test levanta un stack aislado; prod actualiza el proyecto `cronos` conectado a `shared-mysql` y a la red `edge`.
6. **Verificar salud**: test verifica el API desde su red interna; prod recarga Nginx y comprueba la ruta HTTPS `/front2/api/actuator/health`.
7. Jenkins elimina el archivo temporal de entorno del workspace al terminar.

## Requisitos del servidor de Jenkins

- Docker Engine con el plugin **Docker Compose v2** (`docker compose version`).
- El usuario `jenkins` debe poder ejecutar Docker (`sudo usermod -aG docker jenkins` y reiniciar Jenkins).
- Plugins: **Pipeline**, **Git**, **GitHub**, **Credentials Binding**.
- Jenkins accesible desde Internet (o desde GitHub) para recibir el webhook.

## Configuración paso a paso

### 1. Credenciales con las variables de entorno (una por ambiente)

1. Crea un archivo por ambiente basado en [`.env.example`](../.env.example), con valores distintos en cada uno.
   En test incluye credenciales para la base aislada; en prod usa el usuario de `shared-mysql`.
   Ambos requieren `JWT_SECRET` y `ADMIN_PASSWORD` para el primer administrador.
2. En Jenkins: *Manage Jenkins → Credentials → (global) → Add Credentials*, una vez por archivo:
   - **Kind:** Secret file
   - **File:** el archivo del ambiente
   - **ID:** `cronos-test-env` o `cronos-prod-env`
3. Borra los archivos locales. Las contraseñas solo viven en Jenkins.

### 2. Job

Usa dos jobs Pipeline desde SCM (`Cronos` para test y `Cronos-prod` para prod):

1. *New Item* → nombre `cronos-test` (o `cronos-prod`) → **Pipeline**.
2. En *Build Triggers* marca **GitHub hook trigger for GITScm polling**.
3. En *Pipeline*:
   - **Definition:** Pipeline script from SCM
   - **SCM:** Git
   - **Repository URL:** URL del repositorio
   - **Branch Specifier:** `*/test` (o `*/prod`)
   - **Script Path:** `Jenkinsfile`
4. Configura la rama (`*/test` o `*/prod`), activa GitHub Push y usa la credencial Git `josle`.

### 3. Webhook en GitHub

En el repositorio: *Settings → Webhooks → Add webhook*.

- **Payload URL:** `http://3.215.38.138:8080/github-webhook/` (con la barra final)
- **Content type:** `application/json`
- **Events:** *Just the push event*

GitHub enviará un ping; debe responder con un check verde.

## Seguridad de la aplicación

- La API exige un JWT (`Authorization: Bearer …`) en todas las rutas excepto `/api/auth/login` y `/api/actuator/health`.
- Roles: **Administrador** (todo, incluidos usuarios), **Operador** (alta, edición y simulación) y **Observador** (solo lectura).
- Tras el primer despliegue entra con `ADMIN_USERNAME` / `ADMIN_PASSWORD`, crea los usuarios necesarios
  y cambia la contraseña del administrador desde la sección *Usuarios*.

## Puertos

No se publican puertos de backend, frontend ni MySQL en el host. El Nginx edge comparte la red Docker
`edge` y publica únicamente 80/443; producción se atiende bajo `/front2/` y `/front2/api/`.
