# Socios Pro API - Clínica Medical Duarte

API RESTful corporativa desarrollada en **Java 21** y **Spring Boot 3.4.x** para el sistema **Socios Pro** de la **Clínica Medical Duarte (CMD)**. Este backend provee servicios y datos en formato JSON para el cliente Frontend desacoplado, implementando autenticación robusta mediante **Cookies Seguras HttpOnly (Access Token + Refresh Token persistente en PostgreSQL)**, control de acceso basado en roles (RBAC), documentación interactiva OpenAPI/Swagger, persistencia relacional con Spring Data JPA y migraciones automáticas versionadas con Flyway.

---

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** Java 21 (Toolchain configurado en Gradle)
* **Framework Principal:** Spring Boot 3.4.5 (`spring-boot-starter-web`, `spring-boot-starter-validation`)
* **Seguridad:** Spring Security 6.x (Modo Stateless, `BCryptPasswordEncoder`, RBAC, Protección XSS con Cookies HttpOnly y SameSite=Lax)
* **Tokens Criptográficos:** JJWT 0.12.6 (`jjwt-api`, `jjwt-impl`, `jjwt-jackson` con HMAC-SHA256)
* **Documentación de API:** SpringDoc OpenAPI 2.8.5 (Swagger UI interactivo)
* **Persistencia:** Spring Data JPA / Hibernate
* **Base de Datos:** PostgreSQL 16 (Contenedorizada en Docker para desarrollo local: `sociospro_dev_db`)
* **Migraciones de BD:** Flyway (`src/main/resources/db/migration`)
* **Gestor de Construcción:** Gradle (`socios-pro-api`)

---

## 🏗️ Arquitectura del Proyecto

El backend implementa una **Arquitectura en Tres Capas organizada por Features (Package by Feature)** bajo el paquete institucional `com.clinicamedicalduarte.sociospro`, aplicando estrictamente buenas prácticas de **POO** y principios **SOLID** (consulta [`AGENTS.md`](./AGENTS.md) para ver los lineamientos detallados y estándares del proyecto).

Cada módulo de negocio (*feature*) encapsula sus propias tres capas (`controller`, `service`, `repository` + `record`/`entity`):

```text
src/main/java/com/clinicamedicalduarte/sociospro/
├── SociosProApplication.java       # Clase principal de arranque Spring Boot
├── auth/                           # Feature: Autenticación, Sesiones y Seguridad
│   ├── controller/                 # AuthController (login, refresh, logout)
│   ├── service/                    # JwtService, CookieService, RefreshTokenService, CustomUserDetailsService
│   ├── repository/                 # RefreshTokenRepository
│   ├── entity/                     # RefreshToken (Persistencia de tokens en BD)
│   ├── record/                     # LoginRequestDTO, AuthResponseDTO
│   └── config/                     # SecurityConfig (CORS, RBAC), JwtAuthenticationFilter
├── users/                          # Feature: Gestión y Registro de Usuarios
│   ├── controller/                 # RegisterController (Registro administrativo)
│   ├── service/                    # UserService (Reglas de negocio y creación de usuarios)
│   ├── repository/                 # UserRepository, RoleRepository
│   ├── record/                     # UserRegisterRequestDTO, UserRegisterResponseDTO
│   └── entity/                     # User, Role
├── socios/                         # Feature: Módulos propios de Junta de Socios CMD (Próximos)
└── shared/                         # Componentes transversales a toda la API
    └── exceptions/                 # GlobalExceptionHandler (@RestControllerAdvice), ApiErrorDTO
```

---

## 🔒 Seguridad y Flujo de Autenticación (Cookies HttpOnly + Refresh Token)

A diferencia de los esquemas que exponen tokens en el almacenamiento del navegador (`localStorage` / `sessionStorage`), este backend implementa el estándar más seguro de la industria contra ataques **XSS (Cross-Site Scripting)** y manipulación indebida:

### 1. Cookies Seguras e Inaccesibles por JavaScript
* **`access_token`:** Token JWT de vida corta (**10 minutos**). Firma criptográfica HMAC-SHA256. Contiene los roles y la identidad del usuario (`ROLE_ADMIN`, `ROLE_USER`).
* **`refresh_token`:** UUID criptográfico persistido en PostgreSQL. Vida útil de **7 días** si el usuario activa `rememberMe: true`, o de **sesión** (se destruye al cerrar el navegador) si `rememberMe: false`.
* Ambas cookies viajan configuradas con:
  * `HttpOnly = true` (Inaccesibles para cualquier script de cliente).
  * `SameSite = Lax` (Protección contra ataques CSRF en peticiones entre sitios).
  * `Path = /` (Disponible para todo el árbol de la API).

### 2. Endpoints del Módulo de Autenticación
| Método | Endpoint | Acceso | Parámetros | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/login` | Público | Body: `{ "email", "password", "rememberMe" }` | Autentica credenciales, emite cookies `access_token` y `refresh_token`, y retorna datos del usuario. |
| `POST` | `/api/v1/auth/refresh` | Público (Con Cookie) | Cookie: `refresh_token` | Valida expiración y estado de revocación en BD; emite un nuevo `access_token` sin requerir credenciales. |
| `POST` | `/api/v1/auth/logout` | Público (Con Cookie) | Cookie: `refresh_token` (Opcional) | Revoca el token en BD (`revoked = true`) y expira ambas cookies en el cliente (`Max-Age = 0`). |
| `POST` | `/api/v1/users/register`| **Solo ADMIN** | Body: `{ "username", "email", "password", "confirmPassword" }` | Registra nuevos usuarios. Requiere cookie `access_token` con rol `ROLE_ADMIN`. |

### 3. Reintento Transparente en el Frontend (Axios / Interceptores)
1. El cliente web realiza peticiones protegidas (el navegador envía la cookie `access_token` automáticamente).
2. A los 10 minutos, el backend responde `401 Unauthorized` porque el `access_token` venció.
3. El interceptor del Frontend captura el `401`, invoca silenciosamente a `POST /api/v1/auth/refresh`, obtiene una nueva cookie de 10 minutos y reintenta la petición original sin interrumpir al usuario.

---

## 🌐 Configuración de CORS y Comunicación con el Frontend

Para permitir la comunicación desacoplada con el cliente Frontend (React / Vite / Angular):
* **Orígenes permitidos:** `http://localhost:*` y `http://192.168.*:*` (Cubre puertos locales de desarrollo como `5173`, `3000`, `8080`, etc.).
* **Credenciales habilitadas:** `allowCredentials: true` en el backend.
* **⚠️ REGLA DE ORO PARA EL CLIENTE (FRONTEND / POSTMAN):**
  * Toda petición desde el cliente debe incluir **`withCredentials: true`** (en Axios o Fetch) para que el navegador transmita y reciba las cookies de sesión.
  * En **Postman**, el gestor de cookies almacena y adjunta las cookies automáticamente para `localhost`.

---

## 💾 Modelo de Datos y Migraciones (Flyway)

Las migraciones de la base de datos se ejecutan automáticamente al arrancar la aplicación (`src/main/resources/db/migration`):

1. **`V1__create_initial_schema.sql`:**
   * Tabla `users`: Credenciales, correo único, contraseña encriptada (BCrypt), estado `is_active` y timestamps.
   * Tabla `roles`: Roles base del sistema (`USER`, `ADMIN`).
   * Tabla `user_roles`: Relación muchos a muchos con eliminación en cascada.
   * Usuario semilla administrativo para pruebas locales.
2. **`V2__create_refresh_tokens_table.sql`:**
   * Tabla `refresh_tokens`: `token` único, relación `user_id` (`ON DELETE CASCADE`), `expiry_date` con zona horaria, y bandera booleana `revoked`.
   * Índice optimizado en `idx_refresh_tokens_user_id` para búsquedas y revocaciones de sesión.

---

## 📖 Documentación Interactiva de la API (Swagger UI)

Con la aplicación en ejecución en el puerto `8081`:
* **Swagger UI (Consola interactiva):** [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
* **Especificación OpenAPI (JSON crudo para importar en Postman):** [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)

---

## 🚀 Guía Rápida para Levantar la Aplicación (Desarrolladores & QA)

### 1. Requisitos Previos
* **JDK 21** instalado y configurado en el sistema.
* **Docker Desktop** instalado y en ejecución.
* **Git** y **Gradle** (o usar el wrapper `./gradlew` incluido).

### 2. Desplegar la Base de Datos con Docker
Desde la raíz del proyecto, ejecuta:

```bash
docker compose -f docker/docker-compose.yml up -d
```

> **Verificación:** El contenedor `cmd_sociospro_postgres_dev` estará corriendo en el puerto **`5433`** con la base de datos `sociospro_dev_db`.

### 3. Variables de Entorno Requeridas
Configura las siguientes variables en tu IDE (IntelliJ IDEA / VS Code / Eclipse) o en tu terminal antes de iniciar la aplicación:

| Variable | Descripción | Valor para Entorno Local (Docker) |
| :--- | :--- | :--- |
| `JDBC_URL` | URL de conexión JDBC a PostgreSQL | `jdbc:postgresql://localhost:5433/sociospro_dev_db` |
| `JDBC_DRIVER` | Driver oficial de PostgreSQL | `org.postgresql.Driver` |
| `JDBC_USER` | Usuario de desarrollo local | `sociospro_dev_user` |
| `JDBC_PASSWORD` | Contraseña de desarrollo local | `sociospro_dev_password` |

#### Cadena rápida para copiar y pegar en IntelliJ IDEA (`Run/Debug Configurations -> Environment variables`):
```text
JDBC_URL=jdbc:postgresql://localhost:5433/sociospro_dev_db;JDBC_DRIVER=org.postgresql.Driver;JDBC_USER=sociospro_dev_user;JDBC_PASSWORD=sociospro_dev_password
```

### 4. Ejecución del Servidor Backend
* **Desde el IDE:** Ejecuta la clase principal `SociosProApplication.java`.
* **Desde la Terminal:**
  ```bash
  # En Windows (PowerShell / CMD)
  .\gradlew.bat bootRun

  # En Linux / macOS
  ./gradlew bootRun
  ```

> La API iniciará y escuchará peticiones en el puerto: **`http://localhost:8081`**

---

## 🧪 Datos de Prueba para QA

Para probar los flujos de autenticación y autorización sin necesidad de registrar datos previos:

### Usuario Administrador (Seed):
* **Email:** `admin.dev@clinicamedicalduarte.com`
* **Contraseña:** `admin123`
* **Roles:** `USER`, `ADMIN` (Habilitado para registrar nuevos usuarios en `/api/v1/users/register`).

### Flujo de Prueba Recomendado para QA:
1. **Login:** Enviar `POST /api/v1/auth/login` con las credenciales anteriores. Verificar en la pestaña *Cookies* o encabezados que se reciben `access_token` y `refresh_token`.
2. **Acceso Autorizado:** Enviar `POST /api/v1/users/register` para dar de alta un usuario nuevo.
3. **Expiración de Token:** Esperar 10 minutos (o simular token inválido/vencido). La petición responderá `401 Unauthorized`.
4. **Refresco:** Enviar `POST /api/v1/auth/refresh`. Se emitirá una nueva cookie `access_token` válida.
5. **Logout:** Enviar `POST /api/v1/auth/logout`. Ambas cookies se eliminan y el token queda revocado en base de datos.

---

## 📄 Propiedad Institucional

Desarrollado para la **Clínica Medical Duarte (CMD)** - Proyecto **Socios Pro**.
