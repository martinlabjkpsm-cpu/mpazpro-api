# MPAZ PRO 3.º — Microservicios

Microservicios Spring Boot de la app Android **MPAZ PRO 3.º** (DSY1105 · Duoc UC · 2026). Guardan en PostgreSQL los contenidos, las preguntas y los resultados que la app hoy guarda solo en el teléfono.
La estructura (controlador → servicio → repositorio → PostgreSQL) viene de la API de Gas Gotita.

| | |
|---|---|
| Integrantes | Martín Escobar · Rocío Sáez |
| App Android | https://github.com/martinlabjkpsm-cpu/Proyecto---MpazPro |
| Tecnología | Java 21 · Spring Boot 4.1.0 · Spring Data JPA · PostgreSQL (AWS RDS o local) · Swagger |

## 1. Microservicios

| Microservicio | Puerto | Qué guarda | Swagger |
|---|---|---|---|
| `ms-contenidos` | 8080 | Contenidos (OA) y sus preguntas | http://localhost:8080/swagger-ui.html |
| `ms-resultados` | 8081 | Intentos de los estudiantes y sus respuestas | http://localhost:8081/swagger-ui.html |

Cada uno es un proyecto Spring Boot independiente: se ejecuta por separado y tiene sus propias tablas.
`ms-resultados` guarda el `contenidoId` y el `preguntaId` como números, sin llave foránea, porque esos datos viven en `ms-contenidos`.

## 2. Cómo está organizado

```
mpazpro-microservicios/
├── ms-contenidos/src/main/java/cl/mpaz/contenidos/
│   ├── controlador/   Rutas HTTP (/api/v1/...)
│   ├── servicio/      Reglas del negocio (una unidad por asignatura, aprobar solo con desafíos y prueba)
│   ├── repositorio/   Consultas a la base (Spring Data JPA)
│   ├── modelo/        Una clase por tabla (contenido, pregunta)
│   ├── dto/           Datos que entran y salen (mismos nombres de campo que la app)
│   ├── excepcion/     Errores → JSON con 400/404/409
│   └── config/        Swagger y datos iniciales
└── ms-resultados/src/main/java/cl/mpaz/resultados/   (misma estructura; tablas intento y respuesta)
```

**Recorrido de una solicitud:** app Android (Retrofit) → `controlador` → `servicio` → `repositorio` → PostgreSQL → respuesta JSON.

## 3. Cómo ejecutarlo

**1. Crear la base** (solo la primera vez). En el RDS de Gotita, con pgAdmin, DBeaver o `psql`:
```sql
CREATE DATABASE mpazpro;
```
Los dos microservicios usan la misma base, cada uno con sus tablas. Las tablas se crean solas al arrancar (`ddl-auto=update`), y `ms-contenidos` carga los mismos datos ficticios de la app si la tabla está vacía.

**2. Variables de entorno.** Si no se definen, se usa un PostgreSQL local (`localhost:5432/mpazpro`, usuario `postgres`).

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:postgresql://<endpoint-rds>:5432/mpazpro?sslmode=require` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | la contraseña del RDS (no se sube a Git) |

En IntelliJ: *Run → Edit Configurations → Environment variables*. En PowerShell:
```powershell
$env:DB_URL="jdbc:postgresql://<endpoint-rds>:5432/mpazpro?sslmode=require"
$env:DB_USER="postgres"
$env:DB_PASSWORD="<contraseña>"
```

**3. Arrancar** (una terminal por microservicio):
```powershell
cd ms-contenidos
.\mvnw spring-boot:run
```
```powershell
cd ms-resultados
.\mvnw spring-boot:run
```

**4. Comprobar:** `http://localhost:8080/api/v1/estado` → `{"servicio":"ms-contenidos","baseDatos":"mpazpro"}` (y lo mismo en el puerto 8081).

**5. Desde la app:** en el emulador, el `localhost` del PC es `10.0.2.2`, por eso la app usa `http://10.0.2.2:8080/api/v1/` y `http://10.0.2.2:8081/api/v1/`.

**Pruebas unitarias:** `.\mvnw test` en cada carpeta (JUnit 5 + Mockito, sin base de datos).

## 4. Endpoints

Todas las rutas empiezan con `/api/v1`.

### ms-contenidos (puerto 8080)

| Método | Ruta | Para qué | Quién en la app |
|---|---|---|---|
| GET | `/contenidos` · `?asignatura=Matemática` | Listar contenidos | Todos |
| GET | `/contenidos/{id}` | Ver un contenido | Todos |
| POST | `/contenidos` | Crear contenido (queda PENDIENTE) | Docente |
| PUT | `/contenidos/{id}` | Editar, asignar, cambiar intentos, validar informe | Docente |
| PATCH | `/contenidos/{id}/revision` | Aprobar o rechazar | UTP |
| DELETE | `/contenidos/{id}` | Eliminar contenido y sus preguntas | UTP / Docente |
| GET | `/contenidos/{id}/preguntas` · `?tipo=DESAFIO` | Preguntas de un contenido | Todos |
| POST | `/contenidos/{id}/preguntas` | Agregar pregunta | Docente |
| GET · PUT · DELETE | `/preguntas/{id}` | Ver, editar o eliminar una pregunta | Docente |
| GET | `/estado` | Salud del servicio | — |

### ms-resultados (puerto 8081)

| Método | Ruta | Para qué | Quién en la app |
|---|---|---|---|
| POST | `/intentos` | Registrar un intento con sus respuestas | Estudiante |
| GET | `/intentos` · `?estudianteId=&contenidoId=&tipo=` | Listar intentos | Estudiante / Docente |
| GET | `/intentos/contar?estudianteId=&contenidoId=&tipo=PRUEBA` | Intentos usados de la prueba | Estudiante |
| GET | `/intentos/{id}` | Ver un intento con sus respuestas | Docente |
| DELETE | `/intentos/{id}` | Eliminar un intento | Docente |
| GET | `/respuestas?intentoIds=1,2,3` | Respuestas para el informe | Docente |
| GET | `/estado` | Salud del servicio | — |

**Códigos de respuesta:** 200/201/204 éxito · 400 datos inválidos · 404 no existe · 409 conflicto con una regla.

**Reglas del negocio (409):** solo una unidad por asignatura; la UTP no puede aprobar un contenido sin al menos un desafío y una pregunta de prueba final. Para rechazar, la observación es obligatoria (400).

### Ejemplos de cuerpo

`POST /api/v1/contenidos`
```json
{
  "asignatura": "Matemática",
  "unidad": "Unidad 1: Números hasta 1 000",
  "eje": "Números y operaciones",
  "codigoOa": "MA03 OA 02",
  "objetivo": "Leer y escribir números hasta 1 000.",
  "explicacion": "Cada número tiene centenas, decenas y unidades.",
  "maxIntentos": 3
}
```

`PATCH /api/v1/contenidos/1/revision`
```json
{ "estado": "RECHAZADO", "observacionUtp": "Falta un ejemplo resuelto" }
```

`POST /api/v1/intentos`
```json
{
  "estudianteId": 3,
  "contenidoId": 1,
  "tipo": "PRUEBA",
  "respuestas": [
    { "preguntaId": 4, "esCorrecta": true,  "opcionElegida": 1 },
    { "preguntaId": 5, "esCorrecta": false, "opcionElegida": 2 }
  ]
}
```

## 5. Base de datos

```mermaid
erDiagram
  CONTENIDO ||--o{ PREGUNTA : tiene
  INTENTO ||--|{ RESPUESTA : contiene
```

| Tabla | Microservicio | Equivale en la app (Room) |
|---|---|---|
| `contenido` | ms-contenidos | `ContenidoEntity` |
| `pregunta` | ms-contenidos | `PreguntaEntity` |
| `intento` | ms-resultados | `IntentoEntity` |
| `respuesta` | ms-resultados | `RespuestaEntity` |

Los usuarios y la sesión siguen en la app (Room y DataStore).
