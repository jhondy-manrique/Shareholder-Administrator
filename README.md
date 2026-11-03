# Socios Pro API - Clínica Medical Duarte

API RESTful corporativa desarrollada en **Java 21** y **Spring Boot 3.x** para el sistema **Socios Pro** de la **Clínica Medical Duarte (CMD)**. Este proyecto actúa como el backend oficial encargado de proveer servicios y datos al cliente Frontend de **Socios Pro**, integrando persistencia relacional, seguridad para API, migraciones controladas de base de datos y una arquitectura modularizada por funcionalidades (*features*).

---

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** Java 21 (Toolchain configurado en Gradle)
* **Framework Principal:** Spring Boot 3.x (`spring-boot-starter-web`, `spring-boot-starter-validation`)
* **Seguridad:** Spring Security 6.x (Autenticación para API REST, RBAC y `BCryptPasswordEncoder`)
* **Persistencia:** Spring Data JPA / Hibernate
* **Base de Datos:** PostgreSQL 16 (Dockerizado para desarrollo local)
* **Migraciones de BD:** Flyway
* **Gestor de Dependencias:** Gradle (`socios-pro-api`)

---

## 🏗️ Arquitectura del Proyecto

El backend implementa una **Arquitectura en Tres Capas organizada por Features (Package by Feature)** bajo el paquete institucional `com.clinicamedicalduarte.sociospro`, aplicando estrictamente buenas prácticas de **POO** y principios **SOLID** (consulta [`AGENTS.md`](./AGENTS.md) para ver los lineamientos detallados de desarrollo).

Cada módulo de negocio (*feature*) encapsula sus propias tres capas (`controller`, `service`, `repository` + `dto`/`entity`):

```text
src/main/java/com/clinicamedicalduarte/sociospro/
├── SociosProApplication.java   # Clase principal de arranque
├── auth/                       # Feature: Autenticación y Seguridad de la API
│   ├── controller/             # Controladores de autenticación
│   ├── service/                # Lógica de autenticación y CustomUserDetailsService
│   ├── dto/                    # DTOs de petición y respuesta (Login, Tokens)
│   └── config/                 # Configuración de Spring Security (SecurityConfig)
├── users/                      # Feature: Gestión y Registro de Usuarios
│   ├── controller/             # Controladores de usuarios y registro
│   ├── service/                # Lógica de negocio y transacciones (UserService)
│   ├── repository/             # Repositorios Spring Data JPA (UserRepository, RoleRepository)
│   ├── dto/                    # DTOs de entrada/salida y validaciones (UserRegisterDTO)
│   └── entity/                 # Entidades JPA (User, Role)
└── shared/                     # Componentes transversales a toda la API
    ├── controller/             # Controladores generales
    ├── exceptions/             # Manejo global de errores (GlobalExceptionHandler)
    └── config/                 # Configuraciones generales de la API
```

---

## 🔒 Características de Seguridad y Autenticación

* **Desacoplamiento Cliente-Servidor:** Comunicación orientada a servicios para el cliente Frontend de **Socios Pro**.
* **Cifrado de Contraseñas:** `BCryptPasswordEncoder` para almacenar hashes seguros en la base de datos.
* **Control de Acceso Basado en Roles (RBAC):** Sistema de roles configurable (`USER`, `ADMIN`).
* **Manejo Centralizado de Excepciones:** Gestión unificada de errores en el paquete `shared.exceptions`.

---

## 💾 Modelo de Datos y Migraciones (Flyway)

Las migraciones de la base de datos se ejecutan automáticamente al iniciar la aplicación a través de Flyway (`classpath:db/migration`).

El esquema inicial incluye:
1. **users**: Almacena información de la cuenta, estado activo (`is_active`) y sellos de tiempo.
2. **roles**: Contiene los roles del sistema.
3. **user_roles**: Tabla intermedia (Relación Muchos a Muchos) con restricción `ON DELETE CASCADE`.

---

## 🚀 Configuración e Instalación (Entorno de Desarrollo)

### 1. Requisitos Previos
* **JDK 21** instalado (o permitir que Gradle descargue el toolchain configurado).
* Instancia de **PostgreSQL** corriendo (localmente o mediante Docker).
* **Gradle** instalado (o utilizar el wrapper `./gradlew`).

### 2. Despliegue de la Base de Datos de Desarrollo con Docker (Recomendado)

El proyecto incluye una configuración de Docker Compose (`docker/docker-compose.yml`) con PostgreSQL 16 sobre Alpine Linux identificada explícitamente para el entorno de desarrollo (`cmd_sociospro_postgres_dev`).

Para levantar el contenedor de la base de datos desde la raíz del proyecto:

```bash
docker compose -f docker/docker-compose.yml up -d
```

Esto iniciará una instancia de PostgreSQL expuesta en el puerto local `5433` con la base de datos de desarrollo `sociospro_dev_db` lista para recibir conexiones de la API.

---

## 3. Configuración de Variables de Entorno (Desarrollo)

La API utiliza variables de entorno para gestionar las credenciales y la conexión a la base de datos. Para desarrollo local, puedes definirlas en tu IDE, en un archivo `.env` (ignorado en Git) o exportarlas en tu terminal.

> ⚠️ **Importante:** Las credenciales de la base de datos (`JDBC_USER`, `JDBC_PASSWORD`, `JDBC_DRIVER`, `JDBC_URL`) **deben coincidir exactamente** con las configuradas en el archivo `docker/docker-compose.yml`.

### Variables del Sistema (Entorno Dev)

| Variable        | Descripción | Valor para Desarrollo Local (Docker)                     | Estado                                                                                             |
|:----------------| :--- |:---------------------------------------------------------|:---------------------------------------------------------------------------------------------------|
| `JDBC_URL`      | URL de conexión JDBC a PostgreSQL | `jdbc:postgresql://localhost:5433/sociospro_dev_db`      | **Entorno Dev** (Ajustar en QA/Producción según el servidor de BD)                                 |
| `JDBC_DRIVER`   | Driver JDBC de PostgreSQL | `org.postgresql.Driver`                                  | **Fijo**                                                                                           |
| `JDBC_USER`     | Usuario de la base de datos de prueba | `sociospro_dev_user`                                     | Exclusivo Desarrollo Local (Debe coincidir con Docker)                                             |
| `JDBC_PASSWORD` | Contraseña de la base de datos de prueba | `sociospro_dev_password`                                 | Exclusivo Desarrollo Local (Debe coincidir con Docker)                                             |

### Ejemplo de configuración en IntelliJ IDEA
1. Ve al menú superior: `Run` > `Edit Configurations...`
2. Selecciona la configuración de `SociosProApplication`.
3. En el campo **Environment variables**, agrega las variables con el formato:
   `JDBC_URL=jdbc:postgresql://localhost:5433/sociospro_dev_db;JDBC_DRIVER=org.postgresql.Driver;JDBC_USER=sociospro_dev_user;JDBC_PASSWORD=sociospro_dev_password`

---

## 4. Ejecución del Proyecto

**Levantar la base de datos de desarrollo:**
```bash
docker compose -f docker/docker-compose.yml up -d
```

**Iniciar la API REST:**
- Desde el IDE (IntelliJ / Eclipse / VS Code): Ejecuta la clase principal `SociosProApplication`.
- Desde la terminal:
  ```bash
  ./gradlew bootRun
  ```

Una vez iniciada, la aplicación estará disponible en: `http://localhost:8080`

---

## 📝 Usuario Administrador de Prueba (Entorno de Desarrollo)

La migración inicial de Flyway (`V1__create_initial_schema.sql`) crea las tablas e inserta un usuario administrativo identificado para pruebas en desarrollo:

* **Username:** `admin_dev`
* **Email:** `admin.dev@clinicamedicalduarte.com`
* **Password:** `admin123`
* **Roles:** `USER`, `ADMIN`

---

## 📄 Propiedad Institucional

Desarrollado para la **Clínica Medical Duarte (CMD)** - Proyecto **Socios Pro**.
