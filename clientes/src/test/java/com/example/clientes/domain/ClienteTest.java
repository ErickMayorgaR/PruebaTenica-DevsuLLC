package com.example.clientes.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unitario")
@DisplayName("Pruebas Unitarias - Entidad Cliente")
class ClienteTest {

    private Validator validator;
    private Persona persona;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
        // Crear una persona válida para usar en las pruebas
        persona = new Persona(
            "Juan Pérez",
            "Masculino",
            30,
            "1234567890",
            "Calle Principal 123",
            "555-1234"
        );
    }

    @Test
    @DisplayName("Debe crear un Cliente con constructor vacío")
    void testConstructorVacio() {
        Cliente cliente = new Cliente();
        
        assertNotNull(cliente);
        assertNull(cliente.getIdCliente());
        assertNull(cliente.getPersona());
        assertNull(cliente.getContrasena());
        // El estado tiene valor por defecto true en la declaración del campo
        assertTrue(cliente.getEstado());
    }

    @Test
    @DisplayName("Debe crear un Cliente con constructor parametrizado")
    void testConstructorParametrizado() {
        String contrasena = "password123";
        Boolean estado = true;
        
        Cliente cliente = new Cliente(persona, contrasena, estado);
        
        assertNotNull(cliente);
        assertEquals(persona, cliente.getPersona());
        assertEquals(contrasena, cliente.getContrasena());
        assertEquals(estado, cliente.getEstado());
    }

    @Test
    @DisplayName("Debe establecer estado en true por defecto cuando se pasa null")
    void testEstadoPorDefecto() {
        Cliente cliente = new Cliente(persona, "password123", null);
        
        assertNotNull(cliente.getEstado());
        assertTrue(cliente.getEstado());
    }

    @Test
    @DisplayName("Debe establecer y obtener idCliente correctamente")
    void testGetterSetterIdCliente() {
        Cliente cliente = new Cliente();
        Long id = 1L;
        
        cliente.setIdCliente(id);
        
        assertEquals(id, cliente.getIdCliente());
    }

    @Test
    @DisplayName("Debe establecer y obtener persona correctamente")
    void testGetterSetterPersona() {
        Cliente cliente = new Cliente();
        
        cliente.setPersona(persona);
        
        assertEquals(persona, cliente.getPersona());
        assertEquals("Juan Pérez", cliente.getPersona().getNombre());
        assertEquals("1234567890", cliente.getPersona().getIdentificacion());
    }

    @Test
    @DisplayName("Debe establecer y obtener contraseña correctamente")
    void testGetterSetterContrasena() {
        Cliente cliente = new Cliente();
        String contrasena = "miPasswordSegura123";
        
        cliente.setContrasena(contrasena);
        
        assertEquals(contrasena, cliente.getContrasena());
    }

    @Test
    @DisplayName("Debe establecer y obtener estado correctamente")
    void testGetterSetterEstado() {
        Cliente cliente = new Cliente();
        
        cliente.setEstado(true);
        assertTrue(cliente.getEstado());
        
        cliente.setEstado(false);
        assertFalse(cliente.getEstado());
    }

    @Test
    @DisplayName("Debe fallar validación cuando persona es null")
    void testValidacionPersonaNull() {
        Cliente cliente = new Cliente();
        cliente.setContrasena("password123");
        cliente.setEstado(true);
        // persona es null
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getMessage().equals("La persona es obligatoria")));
    }

    @Test
    @DisplayName("Debe fallar validación cuando contraseña es null")
    void testValidacionContrasenaNull() {
        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        cliente.setEstado(true);
        // contrasena es null
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getMessage().equals("La contraseña es obligatoria")));
    }

    @Test
    @DisplayName("Debe fallar validación cuando contraseña está vacía")
    void testValidacionContrasenaVacia() {
        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        cliente.setContrasena("");
        cliente.setEstado(true);
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getMessage().equals("La contraseña es obligatoria")));
    }

    @Test
    @DisplayName("Debe fallar validación cuando contraseña excede 100 caracteres")
    void testValidacionContrasenaExcedeTamano() {
        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        // Crear una contraseña de 101 caracteres
        String contrasenaLarga = "a".repeat(101);
        cliente.setContrasena(contrasenaLarga);
        cliente.setEstado(true);
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getMessage().equals("La contraseña no puede exceder 100 caracteres")));
    }

    @Test
    @DisplayName("Debe pasar validación con datos válidos")
    void testValidacionDatosValidos() {
        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        cliente.setContrasena("password123");
        cliente.setEstado(true);
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Debe mantener la relación con Persona correctamente")
    void testRelacionConPersona() {
        Cliente cliente = new Cliente(persona, "password123", true);
        
        assertNotNull(cliente.getPersona());
        assertSame(persona, cliente.getPersona());
        
        // Verificar que los datos de persona sean accesibles desde cliente
        assertEquals("Juan Pérez", cliente.getPersona().getNombre());
        assertEquals(30, cliente.getPersona().getEdad());
        assertEquals("1234567890", cliente.getPersona().getIdentificacion());
    }

    @Test
    @DisplayName("Debe permitir cambiar la persona asociada")
    void testCambiarPersonaAsociada() {
        Cliente cliente = new Cliente(persona, "password123", true);
        
        Persona nuevaPersona = new Persona(
            "María García",
            "Femenino",
            25,
            "0987654321",
            "Avenida Central 456",
            "555-5678"
        );
        
        cliente.setPersona(nuevaPersona);
        
        assertEquals(nuevaPersona, cliente.getPersona());
        assertEquals("María García", cliente.getPersona().getNombre());
        assertEquals("0987654321", cliente.getPersona().getIdentificacion());
    }
}
