package com.example.clientes.exception;

public class ClienteNotFoundException extends RuntimeException {
    
    public ClienteNotFoundException(String message) {
        super(message);
    }
    
    public ClienteNotFoundException(Long id) {
        super("Cliente con ID " + id + " no encontrado");
    }
}
