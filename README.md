# API Gas El Volcán

API REST para la gestión de la empresa **Gas El Volcán**, desarrollada con una arquitectura de microservicios. La solución separa la administración de usuarios, productos y ventas, y centraliza el acceso a través de un API Gateway.

## Arquitectura

El proyecto está compuesto por cinco aplicaciones Spring Boot:

| Componente | Puerto | Descripción |
|---|---:|---|
| `api-gateway` | `8080` | Punto de entrada de la API. Recibe las solicitudes y las redirige al microservicio correspondiente mediante Spring Cloud Gateway. |
| `eureka-service` | `8761` | Servidor de descubrimiento. Permite que los microservicios se registren y encuentren entre sí. |
| `usuarios-service` | Dinámico (`0`) | Registro, consulta, actualización y eliminación de usuarios; además de autenticación. |
| `productos-service` | Dinámico (`0`) | Administración de productos. |
| `ventas-service` | Dinámico (`0`) | Administración de ventas. |

Los microservicios de usuarios, productos y ventas utilizan el registro de Eureka y exponen sus servicios a través del Gateway. Al tener `server.port=0`, Spring Boot asigna automáticamente un puerto disponible a cada instancia.

### Rutas del API Gateway

Todas las solicitudes se realizan inicialmente contra `http://localhost:8080`.

| Servicio | Ruta |
|---|---|
| Usuarios | `/api/v1/usuarios/**` |
| Productos | `/api/v1/productos/**` |
| Ventas | `/api/v1/ventas/**` |

## Tecnologías utilizadas

- **Java 21**
- **Spring Boot 4.1.2**
- **Spring Cloud Gateway** para el enrutamiento de solicitudes.
- **Netflix Eureka** para el descubrimiento de servicios.
- **Spring Data JPA** para la persistencia de datos.
- **Spring Security** para la seguridad de los endpoints.
- **JSON Web Token (JWT)** para la autenticación.
- **MySQL** como sistema de gestión de bases de datos.
- **Flyway** para el control y ejecución de migraciones SQL.
- **Springdoc OpenAPI / Swagger UI** para documentar y probar los endpoints.
- **Maven** para la gestión de dependencias y construcción.
- **JUnit y MockMvc** para las pruebas de los controladores.

## Requisitos previos

Antes de ejecutar el proyecto, asegúrate de tener instalado:

1. JDK 21.
2. MySQL Server.
3. Maven (opcional, ya que cada módulo incluye Maven Wrapper).
4. Un cliente HTTP, como Postman, para probar los endpoints (opcional).

## Configuración de las bases de datos

La aplicación utiliza tres bases de datos independientes:

- `bd_usuarios`
- `bd_productos`
- `bd_ventas`

Puedes crearlas ejecutando el archivo [`script db.sql`](script%20db.sql) en MySQL:

```sql
CREATE DATABASE bd_usuarios;
CREATE DATABASE bd_productos;
CREATE DATABASE bd_ventas;
```

Los microservicios también tienen configurado `createDatabaseIfNotExist=true` en sus URL JDBC, por lo que MySQL puede crear cada base de datos al conectarse si el usuario tiene los permisos necesarios.

### Credenciales de MySQL

Revisa el archivo `application.properties` de cada microservicio (`usuarios-service`, `productos-service` y `ventas-service`) y configura las credenciales correspondientes a tu entorno:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bd_usuarios?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
```

Cada servicio debe conservar el nombre de su propia base de datos (`bd_usuarios`, `bd_productos` o `bd_ventas`). Si tu usuario MySQL tiene contraseña, debes indicarla en `spring.datasource.password`.

Las tablas se administran mediante migraciones Flyway ubicadas en `src/main/resources/db/migration` dentro de cada microservicio. Hibernate está configurado con `ddl-auto=validate`, por lo que valida el esquema existente en lugar de crearlo automáticamente.

## Ejecución del proyecto

Inicia los componentes en el siguiente orden. Puedes abrir una terminal independiente para cada aplicación.

### 1. Iniciar Eureka

Desde la carpeta raíz del repositorio:

```bash
cd eureka-service
./mvnw spring-boot:run
```

En Windows:

```bat
cd eureka-service
mvnw.cmd spring-boot:run
```

Con Eureka iniciado, puedes acceder al panel de registro en:

[http://localhost:8761](http://localhost:8761)

### 2. Iniciar los microservicios

En terminales independientes, ejecuta cada servicio:

**Usuarios:**

```bash
cd usuarios-service
./mvnw spring-boot:run
```

**Productos:**

```bash
cd productos-service
./mvnw spring-boot:run
```

**Ventas:**

```bash
cd ventas-service
./mvnw spring-boot:run
```

En Windows, reemplaza `./mvnw` por `mvnw.cmd`.

### 3. Iniciar el API Gateway

Una vez iniciado Eureka y los microservicios, ejecuta:

```bash
cd api-gateway
./mvnw spring-boot:run
```

En Windows:

```bat
cd api-gateway
mvnw.cmd spring-boot:run
```

El punto de entrada de la API quedará disponible en `http://localhost:8080`.

## Endpoints principales

Los siguientes endpoints se consumen a través del API Gateway.

### Usuarios

Ruta base: `/api/v1/usuarios`

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/v1/usuarios` | Listar usuarios. |
| `GET` | `/api/v1/usuarios/{id}` | Obtener un usuario por su ID. |
| `POST` | `/api/v1/usuarios` | Registrar un usuario. |
| `PUT` | `/api/v1/usuarios/{id}` | Actualizar un usuario. |
| `DELETE` | `/api/v1/usuarios/{id}` | Eliminar un usuario. |
| `POST` | `/api/v1/usuarios/login` | Iniciar sesión y obtener un token JWT. |

### Productos

Ruta base: `/api/v1/productos`

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/v1/productos` | Listar productos. |
| `GET` | `/api/v1/productos/{id}` | Obtener un producto por su ID. |
| `POST` | `/api/v1/productos` | Registrar un producto. |
| `PUT` | `/api/v1/productos/{id}` | Actualizar un producto. |
| `DELETE` | `/api/v1/productos/{id}` | Eliminar un producto. |

### Ventas

Ruta base: `/api/v1/ventas`

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/v1/ventas` | Listar ventas. |
| `GET` | `/api/v1/ventas/{id}` | Obtener una venta por su ID. |
| `POST` | `/api/v1/ventas` | Registrar una venta. |
| `PUT` | `/api/v1/ventas/{id}` | Actualizar una venta. |
| `DELETE` | `/api/v1/ventas/{id}` | Eliminar una venta. |

> Las operaciones protegidas requieren autenticación. Consulta la documentación OpenAPI de cada servicio para revisar los parámetros, validaciones, ejemplos y respuestas HTTP específicos.

## Autenticación con JWT

El microservicio de usuarios dispone del endpoint de inicio de sesión:

```http
POST http://localhost:8080/api/v1/usuarios/login
Content-Type: application/json
```

Envía las credenciales del usuario en formato JSON, utilizando los campos definidos por `LoginRequest`. Si las credenciales son válidas, el servicio devuelve un token JWT.

Para consumir endpoints protegidos, incluye el token en el encabezado `Authorization`:

```http
Authorization: Bearer TU_TOKEN_JWT
```

La duración del token está configurada en una hora (`3600000` milisegundos) mediante `jwt.expiration-ms`.

**Importante:** antes de desplegar el proyecto, reemplaza el secreto JWT configurado en los archivos `application.properties` por un valor seguro y mantenlo fuera del repositorio. No utilices credenciales ni secretos de desarrollo en producción.

## Documentación Swagger

El API Gateway está configurado para centralizar la documentación OpenAPI de los tres microservicios. Con los servicios iniciados, accede a:

[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

Desde Swagger UI puedes seleccionar la documentación de:

- Productos Service.
- Usuarios Service.
- Ventas Service.

También puedes consultar la documentación OpenAPI directamente en cada microservicio mediante `/v3/api-docs` en el puerto que Eureka le haya asignado.

## Pruebas

Los microservicios incluyen pruebas automatizadas con JUnit y Spring Boot Test. Para ejecutar las pruebas de un módulo, ingresa a su carpeta y ejecuta:

```bash
./mvnw test
```

En Windows:

```bat
mvnw.cmd test
```

El repositorio también incluye el documento [`Plan_de_Pruebas.md`](Plan_de_Pruebas.md), que describe los casos de prueba de los controladores de usuarios, productos y ventas.

## Estructura del repositorio

```text
Api-GasVolcan/
├── api-gateway/
│   └── src/
├── eureka-service/
│   └── src/
├── usuarios-service/
│   └── src/
├── productos-service/
│   └── src/
├── ventas-service/
│   └── src/
├── script db.sql
├── script_ejemplos.txt
├── Plan_de_Pruebas.md
└── README.md
```

Cada microservicio mantiene su propio `pom.xml`, configuración, código fuente, pruebas y, cuando corresponde, migraciones de base de datos.

## Autoría

Proyecto académico de desarrollo de una API REST basada en microservicios para la empresa Gas El Volcán.
