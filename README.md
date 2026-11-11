# Socios Pro API - Clínica Medical Duarte

API RESTful corporativa desarrollada en **Java 21** y **Spring Boot 3.4.x** para el sistema **Socios Pro** de la **Clínica Medical Duarte (CMD)**. Este backend provee servicios y datos en formato JSON para el cliente Frontend desacoplado, implementando autenticación basada en **Tokens JWT (Stateless)** por correo institucional, control de acceso basado en roles (RBAC), documentación interactiva OpenAPI/Swagger, persistencia relacional con Spring Data JPA y migraciones automáticas con Flyway.

---

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** Java 21 (Toolchain configurado en Gradle)
* **Framework Principal:** Spring Boot 3.4.5 (`spring-boot-starter-web`, `spring-boot-starter-validation`)
* **Seguridad:** Spring Security 6.x (Modo Stateless, `BCryptPasswordEncoder`, RBAC)
* **Tokens Criptográficos:** JJWT 0.12.6 (`jjwt-api`, `jjwt-impl`, `jjwt-jackson` con HMAC-SHA256)
* **Documentación de API:** SpringDoc OpenAPI 2.8.5 (Swagger UI interactivo)
* **Persistencia:** Spring Data JPA / Hibernate
* **Base de Datos:** PostgreSQL 16 (Contenedorizada en Docker para desarrollo local: `sociospro_dev_db`)
* **Migraciones de BD:** Flyway
* **Gestor de Construcción:** Gradle (`socios-pro-api`)

---

## 🏗️ Arquitectura del Proyecto

El backend implementa una **Arquitectura en Tres Capas organizada por Features (Package by Feature)** bajo el paquete institucional `com.clinicamedicalduarte.sociospro`, aplicando estrictamente buenas prácticas de **POO** y principios **SOLID** (consulta [`AGENTS.md`](./AGENTS.md) para ver los lineamientos detallados y el inventario de deuda técnica).

Cada módulo de negocio (*feature*) encapsula sus propias tres capas (`controller`, `service`, `repository` + `dto`/`entity`):

```text
src/main/java/com/clinicamedicalduarte/sociospro/
├── SociosProApplication.java       # Clase principal de arranque Spring Boot
├── auth/                           # Feature: Autenticación, Seguridad y JWT
│   ├── controller/                 # Endpoints REST de login (LoginController)
│   ├── service/                    # JwtService (creación/lectura de tokens) y CustomUserDetailsService
│   ├── dto/                        # LoginRequestDTO, AuthResponseDTO
│   └── config/                     # SecurityConfig, JwtAuthenticationFilter (OncePerRequestFilter)
├── users/                          # Feature: Gestión y Registro de Usuarios
│   ├── controller/                 # Endpoints REST de usuarios (RegisterController)
│   ├── service/                    # Lógica de negocio de usuarios (UserService)
│   ├── repository/                 # Repositorios JPA (UserRepository, RoleRepository)
│   ├── dto/                        # UserRegisterDTO (validaciones Jakarta)
│   └── entity/                     # Entidades JPA (User, Role)
├── socios/                         # Feature: Módulos de Junta de Socios CMD (Próximos)
└── shared/                         # Componentes transversales a toda la API
    └── exceptions/                 # GlobalExceptionHandler (@RestControllerAdvice), ApiErrorDTO
```

---

## 🔒 Seguridad y Flujo de Autenticación JWT

* **Autenticación por Correo Institucional:** El usuario inicia sesión enviando `email` y `password`.
* **Tokens JWT (Stateless):** Spring Security opera sin sesiones en memoria RAM (`SessionCreationPolicy.STATELESS`). El servidor emite un JWT firmado criptográficamente con validez de 24 horas.
* **Filtro Interceptor (`JwtAuthenticationFilter`):** Intercepta cada petición entrante, extrae el token del encabezado `Authorization: Bearer <jwt>`, valida la firma/expiración y autentica el contexto en `SecurityContextHolder`.
* **Control de Acceso (RBAC):**
  * `POST /api/v1/auth/login`: Endpoint público.
  * `POST /api/v1/users/register`: Endpoint protegido restringido exclusivamente al rol **ADMIN** (`hasRole('ADMIN')`).
  * Documentación Swagger: Libre acceso en entornos de desarrollo.
  * Resto de rutas: Requieren autenticación válida (`anyRequest().authenticated()`).
* **Manejo Centralizado de Errores (`ApiErrorDTO`):** Todas las excepciones (`400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `500 Internal Server Error`) devuelven una respuesta JSON estructurada y consistente.

---

## 📖 Documentación Interactiva de la API (Swagger UI)

Una vez que la aplicación esté ejecutándose, puedes explorar y probar todos los endpoints en vivo a través del navegador:

* **Swagger UI (Consola interactiva):** `http://localhost:8080/swagger-ui.html`
* **Especificación OpenAPI (JSON crudo para importar en Postman):** `http://localhost:8080/v3/api-docs`

---

## 💾 Modelo de Datos y Migraciones (Flyway)

Las migraciones de la base de datos se ejecutan automáticamente al iniciar la aplicación a través de Flyway (`src/main/resources/db/migration`).

El esquema inicial (`V1__create_initial_schema.sql`) incluye:
1. **users**: Almacena credenciales, `username`, `email` único, hash BCrypt, estado `is_active` y timestamps.
2. **roles**: Roles del sistema (`USER`, `ADMIN`).
3. **user_roles**: Tabla intermedia (Muchos a Muchos) con restricción `ON DELETE CASCADE`.

---

## 🚀 Configuración e Instalación (Entorno de Desarrollo)

### 1. Requisitos Previos
* **JDK 21** instalado (Java 21 Toolchain).
* **Docker Desktop** instalado y en ejecución.
* **Gradle** (o utilizar el wrapper `./gradlew` incluido en el repositorio).

### 2. Despliegue de la Base de Datos Local con Docker

El proyecto incluye una configuración de Docker Compose (`docker/docker-compose.yml`) con PostgreSQL 16 sobre Alpine Linux identificada explícitamente para desarrollo local (`cmd_sociospro_postgres_dev`).

Para levantar el contenedor desde la raíz del proyecto:

```bash
docker compose -f docker/docker-compose.yml up -d
```

Esto iniciará PostgreSQL expuesto en el puerto local **`5433`** con la base de datos `sociospro_dev_db`.

---

## 3. Variables de Entorno (Desarrollo)

La API utiliza variables de entorno para la conexión a la base de datos. Para desarrollo local, puedes definirlas en tu IDE o terminal:

| Variable        | Descripción | Valor para Desarrollo Local (Docker)                     | Estado                                                              |
|:----------------| :--- |:---------------------------------------------------------|:--------------------------------------------------------------------|
| `JDBC_URL`      | URL de conexión JDBC a PostgreSQL | `jdbc:postgresql://localhost:5433/sociospro_dev_db`      | **Entorno Dev**                                                     |
| `JDBC_DRIVER`   | Driver JDBC de PostgreSQL | `org.postgresql.Driver`                                  | **Fijo**                                                            |
| `JDBC_USER`     | Usuario de base de datos de prueba | `sociospro_dev_user`                                     | Exclusivo Desarrollo Local (Coincide con Docker)                   |
| `JDBC_PASSWORD` | Contraseña de base de datos de prueba | `sociospro_dev_password`                                 | Exclusivo Desarrollo Local (Coincide con Docker)                   |

### Cadena para copiar y pegar en IntelliJ IDEA (`Environment variables`):
```text
JDBC_URL=jdbc:postgresql://localhost:5433/sociospro_dev_db;JDBC_DRIVER=org.postgresql.Driver;JDBC_USER=sociospro_dev_user;JDBC_PASSWORD=sociospro_dev_password
```

---

## 4. Ejecución del Proyecto

1. **Levantar base de datos:**
   ```bash
   docker compose -f docker/docker-compose.yml up -d
   ```
2. **Iniciar la API:**
   - Desde el IDE: Ejecuta la clase `SociosProApplication`.
   - Desde la terminal:
     ```bash
     ./gradlew bootRun
     ```

La API estará escuchando peticiones en: `http://localhost:8081`

---

## 📝 Usuario Administrador Semilla (Entorno Dev)

La migración inicial de Flyway crea el siguiente usuario administrativo para pruebas:

* **Email:** `admin.dev@clinicamedicalduarte.com`
* **Username:** `admin_dev`
* **Password:** `admin123`
* **Roles:** `USER`, `ADMIN`

---

## 📄 Propiedad Institucional

Desarrollado para la **Clínica Medical Duarte (CMD)** - Proyecto **Socios Pro**.
