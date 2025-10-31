# Sistema Bancario - Microservicios

Sistema bancario completo basado en arquitectura de microservicios, desarrollado con Spring Boot 3.5.7 y Java 17. El sistema está compuesto por dos microservicios independientes que se comunican a través de RabbitMQ.

## 📋 Descripción General

El proyecto consta de dos microservicios principales:

### 🔹 Microservicio de Clientes
Gestiona toda la información relacionada con los clientes del banco, incluyendo sus datos personales y de identificación.

**Características principales:**
- CRUD completo de clientes
- Gestión de datos personales (nombre, género, edad, dirección, teléfono)
- Validación de identificación única
- Publicación de eventos a RabbitMQ
- Puerto: `8081`

### 🔹 Microservicio de Cuentas
Administra las cuentas bancarias y movimientos financieros de los clientes.

**Características principales:**
- CRUD de cuentas bancarias
- Registro y consulta de movimientos
- Generación de reportes de estado de cuenta
- Consumo de eventos desde RabbitMQ
- Puerto: `8082`

## 🏗️ Arquitectura

Ambos microservicios implementan una arquitectura en capas:

```
Microservicio
├── controller/ # Controladores REST (API endpoints)
├── service/ # Lógica de negocio
├── repository/ # Acceso a datos (JPA)
├── domain/ # Entidades JPA
├── dto/ # Objetos de transferencia de datos
├── exception/ # Manejo de excepciones
└── config/ # Configuraciones (RabbitMQ, etc.)
```

## Tecnologías Utilizadas

### Backend
- **Java 17** - Lenguaje de programación
- **Spring Boot 3.5.7** - Framework principal
  - Spring Web - API REST
  - Spring Data JPA - Persistencia de datos
  - Spring AMQP - Integración con RabbitMQ
  - Spring Boot Validation - Validación de datos
- **Maven** - Gestión de dependencias

### Base de Datos
- **MySQL 8** - Base de datos relacional

### Mensajería
- **RabbitMQ 3** - Message broker para comunicación asíncrona entre microservicios

### Testing
- **JUnit 5** - Framework de pruebas unitarias
- **Karate DSL 1.4.1** - Framework para pruebas de integración
- **Spring Boot Test** - Testing de aplicaciones Spring Boot
- **Postman** - Testing de APIs REST

### Contenedores
- **Docker** - Contenedorización de aplicaciones
- **Docker Compose** - Orquestación de contenedores

## Requisitos Previos

- **Docker** y **Docker Compose** instalados
- **Postman** (opcional, para testing de APIs)

## Inicio Rápido

### 1. Clonar el Repositorio

```bash
git clone https://github.com/ErickMayorgaR/PruebaTenica-DevsuLLC.git
cd PruebaTenica-DevsuLLC
```

### 2. Configurar Base de Datos

El proyecto incluye un script SQL para crear la base de datos y las tablas necesarias:

```bash
# El archivo BaseDatos.sql contiene:
# - Creación de la base de datos 'banco_db'
# - Tablas: persona, cliente, cuenta, movimiento
# - Esquema completo con relaciones
```

**Nota:** No es necesario ejecutar el script manualmente, Docker se encargará de la configuración inicial.

### 3. Levantar los Contenedores

El proyecto está completamente dockerizado. Solo necesitas ejecutar:

```bash
docker-compose up -d
```

Este comando levantará automáticamente:
- **MySQL** - Base de datos (puerto 3307)
- **RabbitMQ** - Message broker (puertos 5672 y 15672)
- **ms-clientes** - Microservicio de Clientes (puerto 8081)
- **ms-cuentas** - Microservicio de Cuentas (puerto 8082)

### 4. Verificar que los Servicios Estén Corriendo

```bash
# Ver logs de todos los servicios
docker-compose logs -f

# Ver logs de un servicio específico
docker-compose logs -f ms-clientes
docker-compose logs -f ms-cuentas
```

### 5. Acceder a los Servicios

- **Microservicio Clientes:** http://localhost:8081
- **Microservicio Cuentas:** http://localhost:8082
- **RabbitMQ Management:** http://localhost:15672 (usuario: guest, password: guest)

## Testing

### Pruebas con Postman

Cada microservicio incluye documentación detallada para pruebas con Postman:

1. **Importar Colección:**
   - Archivo: `Prueba.postman_collection.json`
   - Importar en Postman: `File > Import`

2. **Documentación por Microservicio:**
   - Clientes: `clientes/POSTMAN_CLIENTES.md`
   - Cuentas: `cuentas/POSTMAN_CUENTAS.md`

### Pruebas Unitarias

El microservicio de **Clientes** incluye pruebas unitarias:

```bash
cd clientes
mvn test
```

### Pruebas de Integración (Karate)

El microservicio de **Clientes** incluye una prueba de integración completa usando Karate Framework:

```bash
cd clientes
mvn test -Dtest=IntegracionTestRunner
```

**Documentación:** Ver `clientes/KARATE_INTEGRATION_TESTS.md` para más detalles sobre las pruebas de integración.

## APIs Disponibles

### Microservicio de Clientes (Puerto 8081)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/clientes` | Crear cliente |
| GET | `/clientes` | Listar todos los clientes |
| GET | `/clientes/{id}` | Obtener cliente por ID |
| PUT | `/clientes/{id}` | Actualizar cliente |
| DELETE | `/clientes/{id}` | Eliminar cliente |

### Microservicio de Cuentas (Puerto 8082)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/cuentas` | Crear cuenta |
| GET | `/cuentas` | Listar todas las cuentas |
| GET | `/cuentas/{id}` | Obtener cuenta por ID |
| PUT | `/cuentas/{id}` | Actualizar cuenta |
| DELETE | `/cuentas/{id}` | Eliminar cuenta |
| POST | `/movimientos` | Registrar movimiento |
| GET | `/reportes` | Generar reporte de estado de cuenta |

## Comandos Útiles

### Docker

```bash
# Levantar servicios
docker-compose up -d

# Detener servicios
docker-compose down

# Reconstruir imágenes
docker-compose build

# Ver logs
docker-compose logs -f

# Reiniciar un servicio específico
docker-compose restart ms-clientes
```

### Maven (Para desarrollo local)

```bash
# Compilar proyecto
mvn clean install

# Ejecutar tests
mvn test

# Ejecutar microservicio
mvn spring-boot:run
```

## Estructura del Proyecto

```
PruebaTenica-DevsuLLC/
├── BaseDatos.sql                    # Script de base de datos
├── docker-compose.yml               # Configuración Docker
├── Prueba.postman_collection.json   # Colección Postman
├── README.md                        # Este archivo
├── clientes/                        # Microservicio de Clientes
│   ├── Dockerfile
│   ├── pom.xml
│   ├── POSTMAN_CLIENTES.md
│   ├── KARATE_INTEGRATION_TESTS.md
│   └── src/
├── cuentas/                         # Microservicio de Cuentas
│   ├── Dockerfile
│   ├── pom.xml
│   ├── POSTMAN_CUENTAS.md
│   └── src/
└── mysql_data/                      # Datos persistentes de MySQL
```

## Comunicación entre Microservicios

Los microservicios se comunican de manera asíncrona a través de **RabbitMQ**:

- Cuando se crea/actualiza un cliente, el microservicio de **Clientes** publica un evento
- El microservicio de **Cuentas** escucha estos eventos para mantener sincronizada la información

##  Manejo de Errores

Ambos microservicios implementan manejo centralizado de excepciones con respuestas HTTP apropiadas:

- `200 OK` - Operación exitosa
- `201 Created` - Recurso creado
- `204 No Content` - Eliminación exitosa
- `400 Bad Request` - Error de validación
- `404 Not Found` - Recurso no encontrado
- `409 Conflict` - Conflicto (ej: identificación duplicada)
- `500 Internal Server Error` - Error interno

##  Notas Adicionales

- Los microservicios están configurados para auto-reconectar a MySQL y RabbitMQ
- Los datos de MySQL son persistidos en el volumen `mysql_data/`
- El healthcheck de MySQL asegura que los microservicios solo inicien cuando la BD esté lista
- RabbitMQ Management Console está disponible para monitorear colas y exchanges



