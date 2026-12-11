# MPAZ PRO 3.º — Microservicios

Microservicios Spring Boot de la app Android **MPAZ PRO 3.º** (DSY1105 · Duoc UC · 2026). Guardan en PostgreSQL los usuarios, los contenidos, las preguntas y los resultados de la app (la app usa Room como copia local).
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
| `ms-usuarios` | 8082 | Usuarios de los 4 roles: login, registro, recuperación de PIN, perfil y CRUD del administrador | http://localhost:8082/swagger-ui.html |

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
├── ms-resultados/src/main/java/cl/mpaz/resultados/   (misma estructura; tablas intento y respuesta)
└── ms-usuarios/src/main/java/cl/mpaz/usuarios/       (misma estructura; tabla usuario, filtro de clave de API)
```

**Recorrido de una solicitud:** app Android (Retrofit) → `controlador` → `servicio` → `repositorio` → PostgreSQL → respuesta JSON.

## 3. Cómo ejecutarlo

**1. Crear la base** (solo la primera vez). En el RDS `mpazpro-db` (o en un PostgreSQL local), con pgAdmin, DBeaver o `psql`:
```sql
CREATE DATABASE mpazpro;
```
Los tres microservicios usan la misma base, cada uno con sus tablas. Las tablas se crean solas al arrancar (`ddl-auto=update`), `ms-contenidos` carga los mismos datos ficticios de la app si la tabla está vacía, y `ms-usuarios` crea los usuarios de prueba (`utp01`, `docente01`, `admin01` con PIN 1234; `est01`, `est02` con PIN 1111).

**2. Variables de entorno.** Si no se definen, se usa un PostgreSQL local (`localhost:5432/mpazpro`, usuario `postgres`).

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:postgresql://<endpoint-rds>:5432/mpazpro?sslmode=require` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | la contraseña del RDS (no se sube a Git) |
| `API_KEY` | clave que exige `ms-usuarios` en `/api/v1/usuarios` (encabezado `X-Api-Key`; no se sube a Git) |

En IntelliJ: *Run → Edit Configurations → Environment variables*. En PowerShell:
```powershell
$env:DB_URL="jdbc:postgresql://<endpoint-rds>:5432/mpazpro?sslmode=require"
$env:DB_USER="postgres"
$env:DB_PASSWORD="<contraseña>"
$env:API_KEY="<clave>"
```
Hay un ejemplo en [`.env.example`](.env.example).

**3. Arrancar** (una terminal por microservicio):
```powershell
cd ms-contenidos
.\mvnw spring-boot:run
```
```powershell
cd ms-resultados
.\mvnw spring-boot:run
```
```powershell
cd ms-usuarios
.\mvnw spring-boot:run
```

**4. Comprobar:** `http://localhost:8080/api/v1/estado` → `{"servicio":"ms-contenidos","baseDatos":"mpazpro"}` (y lo mismo en los puertos 8081 y 8082).

**5. Desde la app:** en el emulador, el `localhost` del PC es `10.0.2.2`, por eso la app usa `http://10.0.2.2:8080/api/v1/`, `http://10.0.2.2:8081/api/v1/` y `http://10.0.2.2:8082/api/v1/`. En AWS usa la IP `184.192.105.42`.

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

### ms-usuarios (puerto 8082)

| Método | Ruta | Para qué | Quién en la app |
|---|---|---|---|
| POST | `/auth/login` | Iniciar sesión (401 usuario o PIN incorrecto, 403 cuenta desactivada) | Todos |
| POST | `/auth/registro` | Registrarse (crea un ESTUDIANTE) | Público |
| POST | `/auth/recuperar` | Pedir código de recuperación (usuario y correo deben coincidir; vence en 10 min) | Público |
| POST | `/auth/restablecer` | Definir un PIN nuevo con el código | Público |
| GET | `/usuarios` · `?rol=ESTUDIANTE` | Listar usuarios | Administrador |
| GET | `/usuarios/{id}` | Ver un usuario | Administrador |
| POST | `/usuarios` | Crear usuario con cualquier rol | Administrador |
| PUT | `/usuarios/{id}` | Editar usuario, cambiar rol o activarlo/desactivarlo | Administrador |
| DELETE | `/usuarios/{id}` | Eliminar usuario (409 si es el último administrador activo) | Administrador |
| PUT | `/usuarios/{id}/perfil` | Editar mi perfil (exige el PIN actual) | Todos |
| GET | `/estado` | Salud del servicio | — |

Las rutas `/usuarios/**` exigen el encabezado `X-Api-Key` con el valor de `API_KEY` (`FiltroClaveApi`); `/auth`, `/estado` y Swagger quedan abiertos.
El PIN nunca se guarda en texto plano: se guarda su hash PBKDF2 (`Claves`).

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

`POST /api/v1/auth/login`
```json
{ "usuario": "admin01", "pin": "1234" }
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
  USUARIO
```

| Tabla | Microservicio | Equivale en la app (Room) |
|---|---|---|
| `contenido` | ms-contenidos | `ContenidoEntity` |
| `pregunta` | ms-contenidos | `PreguntaEntity` |
| `intento` | ms-resultados | `IntentoEntity` |
| `respuesta` | ms-resultados | `RespuestaEntity` |
| `usuario` | ms-usuarios | `UsuarioEntity` |

**Tabla `usuario`:** `id`, `usuario` (único), `nombre`, `correo` (único), `rol` (ADMINISTRADOR, UTP, DOCENTE o ESTUDIANTE),
`pin_hash`, `activo`, `codigo_recuperacion`, `codigo_expira` y `fecha_creacion`.
Los ids de los usuarios de prueba coinciden con los de la app (utp01 = 1, docente01 = 2, est01 = 3, est02 = 4, admin01 = 5),
así calzan con los `estudianteId` de ms-resultados. La sesión activa sigue en la app (DataStore).

## 6. Infraestructura en AWS

| Pieza | Detalle |
|---|---|
| Servidor | Instancia EC2 `mpazpro-api` (Ubuntu) con IP elástica `184.192.105.42` |
| Microservicios | ms-contenidos (8080), ms-resultados (8081) y ms-usuarios (8082). Cada uno es un servicio `systemd` que arranca solo al encender la instancia |
| Base de datos | Amazon RDS PostgreSQL `mpazpro-db`, endpoint `mpazpro-db.clemsmboxzas.us-east-1.rds.amazonaws.com:5432`, base `mpazpro` |
| Red | El grupo de seguridad abre los puertos 8080, 8081 y 8082 para la app; el RDS no es público: solo la EC2 se conecta a él |
| Secretos | `DB_PASSWORD` y `API_KEY` se definen como variables de entorno en la EC2; no se suben a GitHub |

Antes de usar la app hay que iniciar el laboratorio de AWS Academy (enciende la EC2 y el RDS).
Prueba rápida: `http://184.192.105.42:8080/api/v1/estado`, `http://184.192.105.42:8081/api/v1/estado` y `http://184.192.105.42:8082/api/v1/estado`.

**Actualizar un microservicio en la EC2** (ejemplo con ms-usuarios):
```bash
cd ~/api-mpazpro && git pull
cd ms-usuarios && ./mvnw clean package -DskipTests
sudo systemctl restart ms-usuarios
```
