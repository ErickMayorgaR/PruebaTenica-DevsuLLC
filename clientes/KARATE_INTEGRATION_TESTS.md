# Pruebas de Integración con Karate DSL

## Descripción

Este proyecto contiene pruebas de integración usando **Karate DSL** que validan la comunicación entre los microservicios de **Clientes** y **Cuentas**.

## Estructura de las Pruebas

```
clientes/
└── src/
    └── test/
        ├── java/
        │   └── integracion/
        │       └── IntegracionTestRunner.java       # Runner de JUnit5 para ejecutar los tests de Karate
        │
        └── resources/
            ├── integracion/
            │   └── clientes-cuentas-integracion.feature   # Escenarios de prueba para clientes y cuentas
            └── karate-config.js                           # Configuración global de Karate (URL base, variables, hooks)

```

## Escenarios de Prueba

Las pruebas cubren los siguientes escenarios:

1. **Crear cliente y cuenta asociada - Flujo completo de integración**
   - Crea un cliente en el microservicio de Clientes
   - Verifica que el cliente se creó correctamente
   - Crea una cuenta asociada al cliente en el microservicio de Cuentas
   - Verifica que la cuenta se creó correctamente
   - Obtiene todas las cuentas del cliente
   - Actualiza el estado de la cuenta

2. **Verificar manejo de errores - Cliente inexistente**
   - Intenta crear una cuenta con un ID de cliente que no existe
   - Valida que se retorna un error 404

3. **Crear múltiples cuentas para un cliente**
   - Crea un cliente
   - Crea una cuenta de ahorro para el cliente
   - Crea una cuenta corriente para el cliente
   - Verifica que el cliente tiene las cuentas creadas anteriormente

4. **Listar todos los clientes y sus cuentas**
   - Obtiene la lista de todos los clientes
   - Obtiene la lista de todas las cuentas

## Requisitos Previos

1. **Java 17** instalado
2. **Maven** instalado
3. **Docker y Docker Compose**
4. **MySQL** en ejecución

## Configuración

El archivo `karate-config.js` configura las URLs base de los microservicios:

- Cliente: `http://localhost:8081`
- Cuentas: `http://localhost:8082`

## Ejecución de las Pruebas

### Paso 1: Iniciar los Microservicios

#### Opción A: Usando Docker Compose (Recomendado)

```bash
# Desde el directorio raíz del proyecto
docker-compose up -d
```

Esto iniciará:
- MySQL en el puerto 3306
- Microservicio de Clientes en el puerto 8081
- Microservicio de Cuentas en el puerto 8082
- RabbitMQ en el puerto 5672

#### Opción B: Ejecutar manualmente

```bash
# Terminal 1 - Microservicio de Clientes
cd clientes
mvn spring-boot:run

# Terminal 2 - Microservicio de Cuentas
cd cuentas
mvn spring-boot:run
```

### Paso 2: Verificar que los servicios están activos

```bash
# Verificar servicio de Clientes
curl http://localhost:8081/clientes

# Verificar servicio de Cuentas
curl http://localhost:8082/cuentas
```

### Paso 3: Ejecutar las Pruebas de Integración

#### Opción A: Usando Maven

```bash
cd clientes
mvn clean test
```

#### Opción B: Ejecutar solo las pruebas de integración

```bash
cd clientes
mvn test -Dtest=IntegracionTestRunner
```

## Estructura del Feature File

```gherkin
Feature: Prueba de Integración entre Microservicios de Clientes y Cuentas

  Background:
    * url clientesBaseUrl
    * def cuentasUrl = cuentasBaseUrl
    * def timestamp = function(){ return java.lang.System.currentTimeMillis() }
    * def uniqueId = timestamp()

  Scenario: Crear cliente y cuenta asociada
    # Pasos de la prueba...
```

## Validaciones Implementadas

Las pruebas validan:

✅ Códigos de respuesta HTTP (201, 200, 404)  
✅ Estructura de respuestas JSON  
✅ Valores específicos en las respuestas  
✅ Relaciones entre entidades (cliente-cuenta)  
✅ Manejo de errores  
✅ Arrays y sus elementos  

## Comandos Útiles

```bash
# Compilar sin ejecutar pruebas
mvn clean compile

# Ejecutar solo las pruebas unitarias (excluir integración)
mvn test -Dtest=!IntegracionTestRunner

# Ver logs detallados
mvn test -X

# Limpiar y ejecutar todo
mvn clean test

# Detener los servicios Docker
docker-compose down

# Ver logs de un servicio específico
docker-compose logs -f clientes
docker-compose logs -f cuentas
```
