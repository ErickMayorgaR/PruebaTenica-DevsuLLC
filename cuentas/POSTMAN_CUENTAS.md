# Colección Postman - API de Cuentas

Documentación completa para probar la API de Cuentas en Postman.

## Configuración Base

- **Base URL:** `http://localhost:8082/cuentas`
- **Puerto:** 8082
- **Content-Type:** application/json

---

## Cuentas Controller (`/cuentas`)

### 1. POST - Crear Cuenta

**URL:** `http://localhost:8082/cuentas`
**Método:** POST
**Headers:**
- Content-Type: application/json

### Body (JSON completo):
```json
{
  "numeroCuenta": "1234567890",
  "tipoCuenta": "Ahorros",
  "saldoInicial": 1000.00,
  "idCliente": 1,
  "estado": true
}
```

**Ejemplo 2 - Cuenta Corriente:**
```json
{
  "numeroCuenta": "9876543210",
  "tipoCuenta": "Corriente",
  "saldoInicial": 5000.00,
  "idCliente": 2,
  "estado": true
}
```

**Notas:**
- `tipoCuenta`: Valores válidos: `Ahorros` o `Corriente`
- `estado` es opcional (por defecto `true`)
- `numeroCuenta` debe ser único

---

### 2. GET - Obtener Cuenta por ID

**URL:** `http://localhost:8082/cuentas/{id}`
**Método:** GET

### Ejemplo:
```
GET http://localhost:8082/cuentas/1
```

---

### 3. GET - Obtener Cuenta por Número

**URL:** `http://localhost:8082/cuentas/numero/{numeroCuenta}`
**Método:** GET

### Ejemplo:
```
GET http://localhost:8082/cuentas/numero/1234567890
```

---

### 4. GET - Listar Todas las Cuentas

**URL:** `http://localhost:8082/cuentas`
**Método:** GET

---

### 5. GET - Obtener Cuentas por Cliente

**URL:** `http://localhost:8082/cuentas/cliente/{idCliente}`
**Método:** GET

### Ejemplo:
```
GET http://localhost:8082/cuentas/cliente/1
```

---

### 6. PUT - Actualizar Cuenta
**URL:** `http://localhost:8082/cuentas/{id}`
**Método:** PUT
**Headers:**
- Content-Type: application/json

### Ejemplo:
```
PUT http://localhost:8082/cuentas/1
```

### Body (JSON):
```json
{
  "numeroCuenta": "1234567890",
  "tipoCuenta": "Corriente",
  "saldoInicial": 1500.00,
  "idCliente": 1,
  "estado": false
}
```

---

## Movimientos Controller (`/movimientos`)

### 1. POST - Crear Movimiento - Depósito
**URL:** `http://localhost:8082/movimientos`
**Método:** POST
**Headers:**
- Content-Type: application/json

### Body (JSON completo):
```json
{
  "idCuenta": 1,
  "tipoMovimiento": "Deposito",
  "valor": 500.00
}
```

**Ejemplo 2 - Retiro:**
```json
{
  "idCuenta": 1,
  "tipoMovimiento": "Retiro",
  "valor": 200.00
}
```

**Notas:**
- `tipoMovimiento`: Valores válidos: `Deposito` o `Retiro`
- `valor` debe ser mayor a 0
- El sistema calcula automáticamente el saldo resultante
- Para retiros, verifica que haya saldo suficiente

---

### 2. GET - Obtener Movimiento por ID
**URL:** `http://localhost:8082/movimientos/{id}`
**Método:** GET

### Ejemplo:
```
GET http://localhost:8082/movimientos/1
```
---

### 3. GET - Obtener Todos los Movimientos
**URL:** `http://localhost:8082/movimientos`
**Método:** GET

---

### 4. GET - Obtener Movimientos por Cuenta
**URL:** `http://localhost:8082/movimientos/cuenta/{idCuenta}`
**Método:** GET

### Ejemplo:
```
GET http://localhost:8082/movimientos/cuenta/1
```

---

### 5. PUT - Actualizar Movimiento
**URL:** `http://localhost:8082/movimientos/{id}`
**Método:** PUT
**Headers:**
- Content-Type: application/json

### Body (JSON completo):
```json
{
  "idCuenta": 1,
  "tipoMovimiento": "Deposito",
  "valor": 750.00
}
```

---

## Reportes Controller (`/reportes`)

### 1. GET - Estado de Cuenta
**URL:** `http://localhost:8082/reportes`
**Método:** GET
**Query Parameters:**
- `cliente`: ID del cliente (obligatorio)
- `fecha`: Rango de fechas en formato `desde,hasta` o `desde-hasta` (obligatorio)

**Ejemplos de URLs:**

**Formato 1 - Solo fechas (recomendado):**
```
http://localhost:8082/reportes?cliente=1&fecha=2025-01-01,2025-01-31
```

**Formato 2 - Con guión:**
```
http://localhost:8082/reportes?cliente=1&fecha=2025-01-01-2025-01-31
```

**Formato 3 - Con fecha y hora completa:**
```
http://localhost:8082/reportes?cliente=1&fecha=2025-01-01T00:00:00,2025-01-31T23:59:59
```

**Formato 4 - Rango del mes actual:**
```
http://localhost:8082/reportes?cliente=1&fecha=2025-10-01,2025-10-31
```

**Respuesta esperada:**
```json
{
  "reporte": "Estado de Cuenta",
  "clienteId": 1,
  "fechaDesde": "2025-01-01T00:00:00",
  "fechaHasta": "2025-01-31T00:00:00",
  "fechaGeneracion": "2025-10-29T17:35:00",
  "totalCuentas": 2,
  "cuentas": [
    {
      "numeroCuenta": "1234567890",
      "tipoCuenta": "Ahorros",
      "estado": "Activa",
      "saldoInicial": 1000.00,
      "saldoActual": 1300.00,
      "cantidadMovimientos": 2,
      "movimientos": [
        {
          "fecha": "2025-01-15T10:30:00",
          "tipoMovimiento": "Deposito",
          "valor": 500.00,
          "saldoResultante": 1500.00
        },
        {
          "fecha": "2025-01-20T14:15:00",
          "tipoMovimiento": "Retiro",
          "valor": 200.00,
          "saldoResultante": 1300.00
        }
      ]
    }
  ]
}
```

---

## Validaciones y Reglas

### Cuenta:
- `numeroCuenta`: No puede estar vacío, debe ser único
- `tipoCuenta`: Solo acepta `Ahorros` o `Corriente`
- `saldoInicial`: Debe ser >= 0
- `idCliente`: Es obligatorio

### Movimiento:
- `idCuenta`: Debe existir en la base de datos
- `tipoMovimiento`: Solo acepta `Deposito` o `Retiro`
- `valor`: Debe ser > 0
- Para retiros: El saldo debe ser suficiente (error si hay fondos insuficientes)

### Reporte:
- `cliente`: Es obligatorio
- `fecha`: Es obligatorio, formato válido: `yyyy-MM-dd` o `yyyy-MM-ddTHH:mm:ss`
- La fecha desde debe ser <= fecha hasta

---

## NOTAS ADICIONALES

- La aplicación usa MySQL en `localhost:3306/banco_db`
- Los IDs se generan automáticamente al crear registros
- El sistema usa `LocalDateTime` (ISO-8601)
- Use punto (.) para decimales, no coma: `1000.00` ✓ `1000,00` ✗

---
