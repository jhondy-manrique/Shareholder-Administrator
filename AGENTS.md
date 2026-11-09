# AGENTS.md - Reglas y Estándares de Desarrollo para Socios Pro (Backend API REST)

## 1. Contexto Institucional del Proyecto
Este repositorio corresponde al **Backend API REST** del sistema **Socios Pro** perteneciente a la **Clínica Medical Duarte (CMD)**. Su propósito es servir exclusivamente como proveedor de servicios y datos (JSON) para el cliente Frontend de Socios Pro, desacoplando por completo la capa de presentación (sin vistas HTML ni Thymeleaf en el servidor).

* **Organización / Institución:** Clínica Medical Duarte (`com.clinicamedicalduarte`)
* **Sistema:** Socios Pro (`sociospro`)
* **Paquete Raíz Oficial:** `com.clinicamedicalduarte.sociospro`
* **Clase Principal:** `SociosProApplication`

---

## 2. Stack Tecnológico Base
* **Lenguaje:** Java 21 (configurado vía Gradle Toolchain)
* **Framework:** Spring Boot 3.x
* **Seguridad:** Spring Security 6.x (Orientado a API REST Stateless / Token JWT o sesiones desacopladas, BCryptPasswordEncoder, RBAC)
* **Persistencia:** Spring Data JPA / Hibernate
* **Base de Datos:** PostgreSQL 16 (Contenedorizada en Docker para desarrollo local: `sociospro_dev_db`)
* **Migraciones:** Flyway (`src/main/resources/db/migration`)
* **Gestor de Construcción:** Gradle (`socios-pro-api`)

---

## 3. Arquitectura: 3 Capas Modularizada por Features (Package by Feature)

El proyecto mantiene una **arquitectura de 3 capas organizada por módulos de negocio (features)** en lugar de agrupar todas las clases del proyecto en paquetes técnicos globales.

### Estructura de Directorios Oficial
Cada funcionalidad de negocio (*feature*) contiene internamente sus propias 3 capas (Presentación/API, Negocio/Servicio y Persistencia/Datos), manteniendo los elementos transversales en el paquete `shared`:

```text
src/main/java/com/clinicamedicalduarte/sociospro/
├── SociosProApplication.java       # Punto de entrada de Spring Boot
├── auth/                           # Feature: Autenticación y Seguridad
│   ├── controller/                 # Capa de Presentación: Controladores de autenticación
│   ├── service/                    # Capa de Negocio: CustomUserDetailsService, AuthService
│   ├── repository/                 # Capa de Persistencia (si aplica específico de auth)
│   ├── dto/                        # LoginRequestDTO, LoginResponseDTO, TokenDTO
│   └── config/                     # SecurityConfig, filtros JWT/CORS
├── users/                          # Feature: Gestión de Usuarios y Registro
│   ├── controller/                 # Controladores de usuarios y registro
│   ├── service/                    # UserService (Lógica de negocio y transacciones)
│   ├── repository/                 # UserRepository, RoleRepository
│   ├── dto/                        # UserRegisterDTO, UserResponseDTO
│   └── entity/                     # User, Role
├── socios/                         # Feature: Módulos propios de Junta de Socios CMD (próximos)
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── dto/
│   └── entity/
└── shared/                         # Componentes Transversales a toda la API
    ├── controller/                 # Controladores generales / estado de la API
    ├── exceptions/                 # GlobalExceptionHandler (@RestControllerAdvice), ApiErrorDTO
    ├── config/                     # Configuraciones globales (CORS, OpenAPI/Swagger, Jackson)
    └── utils/                      # Utilidades y constantes generales
```

### Responsabilidades Estrictas por Capa
1. **Capa de Presentación (`controller` + `dto`):**
   * Usar exclusivamente `@RestController` y `@RequestMapping("/api/v1/...")`.
   * Prohibido retornar vistas (`String` hacia plantillas HTML) o usar `org.springframework.ui.Model`.
   * Recibir y devolver únicamente **DTOs** encapsulados en `ResponseEntity<T>`, usando códigos de estado HTTP semánticos (`200 OK`, `201 Created`, `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found`, `500 Internal Server Error`).
   * Validar las entradas usando Jakarta Validation (`@Valid`, `@NotBlank`, `@Email`, etc.).
2. **Capa de Lógica de Negocio (`service`):**
   * Contiene todas las reglas de negocio, validaciones de dominio y orquestación.
   * Manejo explícito de transacciones con `@Transactional` (para escritura) y `@Transactional(readOnly = true)` (para consultas).
   * Realizar el mapeo entre Entidades y DTOs (las entidades JPA **nunca** deben salir hacia el controlador ni exponerse en respuestas JSON).
3. **Capa de Acceso a Datos (`repository` + `entity`):**
   * Interfaces que extienden de `JpaRepository` y entidades anotadas con Jakarta Persistence (`@Entity`, `@Table`).
   * Sin lógica de negocio dentro de los repositorios ni acoplamiento con DTOs de presentación.

---

## 4. Buenas Prácticas de POO y Principios SOLID

Todo código nuevo o refactorizado por desarrolladores o agentes de IA debe cumplir estrictamente con:

### Principios SOLID
* **S - Single Responsibility Principle (Responsabilidad Única):** Cada clase debe tener una única razón para cambiar. Los controladores solo coordinan peticiones/respuestas HTTP; los servicios solo ejecutan lógica de negocio; los repositorios solo acceden a datos; el mapeo y las validaciones tienen responsabilidades claras.
* **O - Open/Closed Principle (Abierto/Cerrado):** Diseñar componentes abiertos a la extensión pero cerrados a la modificación (ej. estrategias de validación, filtros de seguridad o manejadores de eventos).
* **L - Liskov Substitution Principle (Sustitución de Liskov):** Las implementaciones de servicios o subclases deben poder sustituir a sus interfaces o clases base sin alterar el comportamiento esperado del programa.
* **I - Interface Segregation Principle (Segregación de Interfaces):** Preferir interfaces pequeñas y específicas por dominio/feature en lugar de interfaces monolíticas gigantes.
* **D - Dependency Inversion Principle (Inversión de Dependencias):**
  * **Inyección por Constructor Obligatoria:** Todos los componentes deben inyectar sus dependencias mediante constructor y declarar sus atributos como `private final`. Queda prohibido el uso de `@Autowired` directamente sobre campos (*field injection*).
  * Depender de abstracciones (interfaces) cuando la lógica de negocio requiera desacoplamiento o múltiples implementaciones.

### Programación Orientada a Objetos (POO)
* **Encapsulamiento:** Atributos privados en todas las entidades y clases, exponiendo únicamente los métodos necesarios. Evitar el modelo anémico cuando una regla pertenezca intrínsecamente al estado de la entidad, y evitar exponer colecciones mutables sin control.
* **Inmutabilidad en DTOs:** Preferir el uso de `record` de Java 21 o clases inmutables para los DTOs de entrada y salida de la API.
* **Manejo Centralizado de Excepciones:** Ningún controlador debe capturar excepciones genéricas con bloques `try-catch` repetitivos. Se debe utilizar `@RestControllerAdvice` en `shared/exceptions/GlobalExceptionHandler` para devolver respuestas JSON estandarizadas de error.

---

## 5. Reglas de Base de Datos, Migraciones y Entornos (Dev vs Prod)
* **Separación Estricta de Entornos:** Los nombres de bases de datos, contenedores y usuarios de prueba locales deben llevar explícitamente el sufijo `_dev` (ej. `sociospro_dev_db`, `sociospro_dev_user`, `admin_dev`) para distinguirlos inequívocamente de los entornos productivos de la Clínica Medical Duarte.
* **Flyway como Única Fuente de Verdad del Esquema:** Cualquier cambio en tablas, columnas, índices o datos semilla debe realizarse mediante un nuevo archivo de migración versionado (`V2__...sql`, `V3__...sql`) en `src/main/resources/db/migration`. Nunca modificar migraciones ya ejecutadas en ambientes compartidos.
* **Variables de Entorno y Secretos:** Las credenciales (`JDBC_URL`, `JDBC_USER`, `JDBC_PASSWORD`, `JDBC_DRIVER`, secretos JWT, etc.) jamás deben escribirse en duro (*hardcoded*) dentro de `application.properties`. Siempre deben inyectarse mediante variables de entorno.
* **Docker para Desarrollo Local:** Mantener `docker/docker-compose.yml` funcional y sincronizado con las variables de entorno documentadas en el `README.md`.
