package com.example.clientes.exception;

public class DuplicateIdentificacionException extends RuntimeException {
    
    public DuplicateIdentificacionException(String identificacion) {
        super("Ya existe un cliente con la identificación: " + identificacion);
    }
}
