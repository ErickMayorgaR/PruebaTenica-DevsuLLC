# Colección Postman - API de Clientes

Documentación completa para probar la API de Clientes en Postman.

## Configuración Base

- **Base URL:** `http://localhost:8081/clientes`
- **Puerto:** 8081
- **Content-Type:** application/json

---

## 1. POST - Crear Cliente

**URL:** `http://localhost:8081/clientes`  
**Método:** `POST`  
**Headers:**
- Content-Type: application/json

### Body (JSON completo):
```json
{
  "nombre": "Juan Pérez",
  "genero": "Masculino",
  "edad": 30,
  "identificacion": "1234567890",
  "direccion": "Calle Principal #123",
  "telefono": "555-1234",
  "contrasena": "password123",
  "estado": true
}
```

### Body (campos mínimos obligatorios):
```json
{
  "nombre": "María García",
  "identificacion": "0987654321",
  "contrasena": "securePass456"
}
```

### Respuesta Exitosa (201 CREATED):
```json
{
  "clienteId": 1,
  "nombre": "Juan Pérez",
  "genero": "Masculino",
  "edad": 30,
  "identificacion": "1234567890",
  "direccion": "Calle Principal #123",
  "telefono": "555-1234",
  "estado": true
}
```

---

## 2. GET - Listar Todos los Clientes

**URL:** `http://localhost:8081/clientes`  
**Método:** `GET`  

### Respuesta Exitosa (200 OK):
```json
[
  {
    "clienteId": 1,
    "nombre": "Juan Pérez",
    "genero": "Masculino",
    "edad": 30,
    "identificacion": "1234567890",
    "direccion": "Calle Principal #123",
    "telefono": "555-1234",
    "estado": true
  },
  {
    "clienteId": 2,
    "nombre": "María García",
    "genero": "Femenino",
    "edad": 25,
    "identificacion": "0987654321",
    "direccion": "Avenida Central #456",
    "telefono": "555-5678",
    "estado": true
  }
]
```

---

## 3. GET - Obtener Cliente por ID

**URL:** `http://localhost:8081/clientes/{id}`  
**Método:** `GET`  

### Ejemplo:
```
GET http://localhost:8081/clientes/1
```

### Respuesta Exitosa (200 OK):
```json
{
  "clienteId": 1,
  "nombre": "Juan Pérez",
  "genero": "Masculino",
  "edad": 30,
  "identificacion": "1234567890",
  "direccion": "Calle Principal #123",
  "telefono": "555-1234",
  "estado": true
}
```

### Respuesta Error (404 NOT FOUND):
```json
{
  "timestamp": "2025-10-29T23:38:00.000+00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Cliente no encontrado con ID: 1",
  "path": "/clientes/1"
}
```

---

## 4. PUT - Actualizar Cliente

**URL:** `http://localhost:8081/clientes/{id}`  
**Método:** `PUT`  
**Headers:**
- Content-Type: application/json

### Ejemplo:
```
PUT http://localhost:8081/clientes/1
```

### Body (JSON):
```json
{
  "nombre": "Juan Pérez Actualizado",
  "genero": "Masculino",
  "edad": 31,
  "identificacion": "1234567890",
  "direccion": "Avenida Reforma #456",
  "telefono": "555-5678",
  "contrasena": "newPassword789",
  "estado": true
}
```

### Respuesta Exitosa (200 OK):
```json
{
  "clienteId": 1,
  "nombre": "Juan Pérez Actualizado",
  "genero": "Masculino",
  "edad": 31,
  "identificacion": "1234567890",
  "direccion": "Avenida Reforma #456",
  "telefono": "555-5678",
  "estado": true
}
```

---

## 5. DELETE - Eliminar Cliente

**URL:** `http://localhost:8081/clientes/{id}`  
**Método:** `DELETE`  
**Body:** Ninguno

### Ejemplo:
```
DELETE http://localhost:8081/clientes/1
```

### Respuesta Exitosa (204 NO CONTENT):
Sin contenido en el body.

### Respuesta Error (404 NOT FOUND):
```json
{
  "timestamp": "2025-10-29T23:38:00.000+00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Cliente no encontrado con ID: 1",
  "path": "/clientes/1"
}
```

---

## Validaciones y Reglas

### Campos Obligatorios:
- ✅ `nombre` - Obligatorio, máximo 100 caracteres
- ✅ `identificacion` - Obligatorio, máximo 20 caracteres, debe ser único
- ✅ `contrasena` - Obligatorio, máximo 100 caracteres

### Campos Opcionales:
- `genero` - Máximo 20 caracteres
- `edad` - Debe ser mayor a 0
- `direccion` - Máximo 200 caracteres
- `telefono` - Máximo 15 caracteres
- `estado` - Boolean (true/false)

---

## Notas Adicionales

- La contraseña NO se devuelve en las respuestas por seguridad
- El campo `clienteId` es autogenerado por la base de datos
- La aplicación usa MySQL en `localhost:3306/banco_db`
- Los eventos de creación de clientes se publican en RabbitMQ
- Todas las operaciones están validadas con Bean Validation (Jakarta Validation)
