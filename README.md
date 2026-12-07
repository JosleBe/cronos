# Cronos · Agencia de Viajes en el Tiempo

Aplicación web para administrar una agencia que envía viajeros al pasado y al futuro.
Además de los CRUD, incluye un **motor de simulación**: al regresar una expedición se determina
si la misión tuvo éxito, qué artefactos se recuperaron, si se generaron paradojas y cuánto se
desgastó la máquina. El objetivo operativo es mantener estable la línea temporal.

## Stack

| Capa          | Tecnología                                                          |
|---------------|---------------------------------------------------------------------|
| Frontend      | React 19 + Vite, React-Bootstrap 5, Bootstrap Icons, Chart.js       |
| Backend       | Spring Boot 4 (Java 21), Spring Data JPA, Bean Validation, Flyway   |
| Base de datos | MySQL 8.4                                                           |
| Seguridad     | Spring Security + JWT (HS256), contraseñas con BCrypt, 3 roles      |
| Despliegue    | Docker Compose + Jenkins (webhook sobre las ramas `test` y `prod`)  |

## Módulos (CRUD)

| Módulo          | Reglas destacadas                                                                 |
|-----------------|-----------------------------------------------------------------------------------|
| Viajeros        | Acumulan experiencia y rango (Recluta → Leyenda). Pueden quedar varados.          |
| Máquinas        | Pierden integridad con cada salto; se averían o se pierden en el tiempo.          |
| Épocas          | Destinos con año (a.C./d.C./futuro) y nivel de riesgo.                            |
| Expediciones    | Ciclo `Planeada → En curso → Completada/Abortada`. Solo se editan si están planeadas. |
| Paradojas       | Reducen la estabilidad temporal. Se asignan agentes para corregirlas.             |
| Artefactos      | Se generan automáticamente al regresar, según la era del destino.                 |

| Usuarios        | Solo administradores. Siempre queda al menos un administrador activo.             |

Complementos: centro de control con indicadores y línea del tiempo, ficha de detalle con relaciones
y una bitácora de eventos de solo lectura.

### Acceso y roles

| Rol           | Consultar | Crear / editar / operar simulación | Eliminar | Gestionar usuarios |
|---------------|:---------:|:----------------------------------:|:--------:|:------------------:|
| Administrador | ✔         | ✔                                  | ✔        | ✔                  |
| Operador      | ✔         | ✔                                  |          |                    |
| Observador    | ✔         |                                    |          |                    |

La interfaz oculta lo que el rol no permite y la API lo rechaza con 403. El primer administrador se crea
al arrancar con una base sin usuarios, a partir de `ADMIN_USERNAME` y `ADMIN_PASSWORD`.
La bitácora registra qué usuario hizo cada operación.

### Reglas de negocio principales

- La máquina debe tener autonomía suficiente para llegar al año destino.
- Los destinos de riesgo *Extremo* requieren autorización nivel 4 o superior.
- Para lanzar: viajero activo, máquina operativa con integridad ≥ 20% y ninguno en otra misión.
- No se eliminan registros con dependencias (HTTP 409) ni expediciones en tránsito.
- Estabilidad temporal = 100% − 2% por cada punto de severidad de paradojas abiertas.

## Estructura

```
cronos/
├── backend/            API REST (Spring Boot)
│   └── src/main/
│       ├── java/mx/cronos/
│       │   ├── dominio/      Entidades JPA y catálogos
│       │   ├── repositorio/  Repositorios Spring Data
│       │   ├── servicio/     Lógica de los CRUD y estadísticas
│       │   ├── simulacion/   Motor de la agencia y fórmulas de probabilidad
│       │   ├── seguridad/    Spring Security, JWT y administrador inicial
│       │   ├── web/          Controladores y DTOs
│       │   └── error/        Manejo centralizado de errores
│       └── resources/db/migration/  Migraciones Flyway (esquema y datos de ejemplo)
├── frontend/           SPA en React (servida por nginx en producción)
├── docs/JENKINS.md     Guía de configuración del despliegue continuo
├── docker-compose.yml
├── Jenkinsfile
└── .env.example        Plantilla de variables (sin secretos)
```

## Ejecutar con Docker

```bash
cp .env.example .env      # completa contraseñas, JWT_SECRET y ADMIN_PASSWORD
docker compose up -d --build
```

La aplicación queda en `http://localhost:8090` (o el `APP_PORT` que definas). Entra con `ADMIN_USERNAME` / `ADMIN_PASSWORD`.
Flyway crea el esquema y carga datos de ejemplo en el primer arranque.

## Desarrollo local

**Requisitos:** Java 21, Node 22+, MySQL 8 (o el servicio `db` de Docker).

```bash
# Base de datos (expuesta en el puerto 3307)
docker run -d --name cronos-mysql -p 3307:3306 \
  -e MYSQL_DATABASE=cronos -e MYSQL_USER=cronos \
  -e MYSQL_PASSWORD=<tu-contraseña> -e MYSQL_ROOT_PASSWORD=<otra-contraseña> mysql:8.4

# Backend → http://localhost:8080
cd backend
DB_PASSWORD=<tu-contraseña> JWT_SECRET=<clave-de-32+-caracteres> ADMIN_PASSWORD=<contraseña-admin> ./mvnw spring-boot:run

# Frontend → http://localhost:5173 (redirige /api al backend)
cd frontend
npm install
npm run dev               # CRONOS_API_URL=http://localhost:XXXX si el backend usa otro puerto
```

Variables del backend: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_HORAS`, `ADMIN_USERNAME`,
`ADMIN_PASSWORD`, `SERVER_PORT`, `CRONOS_ANIO_ACTUAL`.

### Pruebas y calidad

```bash
cd backend && ./mvnw test     # pruebas unitarias (simulación, tokens y usuarios)
cd frontend && npm run lint   # ESLint
```

## API

Todas las rutas requieren `Authorization: Bearer <token>` salvo el login y el health check.

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/auth/login` | `{ "username", "password" }` → `{ token, expira, usuario }` |
| GET | `/api/auth/yo` | Usuario de la sesión |
| GET/POST/PUT/DELETE | `/api/usuarios[/{id}]` | Gestión de usuarios (administrador) |
| GET/POST | `/api/{recurso}` | Listar / crear (`viajeros`, `maquinas`, `epocas`, `expediciones`, `paradojas`, `artefactos`) |
| GET/PUT/DELETE | `/api/{recurso}/{id}` | Consultar / actualizar / eliminar |
| GET | `/api/expediciones?viajeroId=&maquinaId=&epocaId=` | Filtros para relaciones |
| GET | `/api/paradojas?expedicionId=`, `/api/artefactos?expedicionId=` | Filtros para relaciones |
| POST | `/api/expediciones/{id}/lanzar` · `/regresar` · `/abortar` | Ciclo de vida de una expedición |
| POST | `/api/paradojas/{id}/resolver` | Asignar agente (`{ "agenteId": 1 }`) |
| POST | `/api/maquinas/{id}/reparar` | Reparar o rescatar una máquina |
| GET | `/api/stats` | Indicadores del centro de control |
| GET | `/api/bitacora?limit=&expedicionId=` | Eventos registrados |
| GET | `/api/catalogos` | Valores permitidos de las listas y tabla de rangos |
| GET | `/api/actuator/health` | Salud del servicio |

Los errores responden `{ "error": "...", "details": ["..."] }` con códigos 400, 401, 403, 404 o 409.

## Ramas y despliegue

- `develop`: integración.
- `test`: cada push despliega el ambiente de pruebas con Jenkins (webhook de GitHub).
- `prod`: cada push despliega producción.
- `main`: rama por defecto; refleja la última versión liberada.

Configuración detallada en [docs/JENKINS.md](docs/JENKINS.md). Las credenciales nunca se versionan:
viven en `.env` (local) o en una credencial *Secret file* de Jenkins.
