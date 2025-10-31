package com.example.clientes.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ClienteEliminadoEventDTO implements Serializable {
    private Long idCliente;
    private String identificacion;
    private LocalDateTime fechaEliminacion;

    public ClienteEliminadoEventDTO() {
    }

    public ClienteEliminadoEventDTO(Long idCliente, String identificacion, LocalDateTime fechaEliminacion) {
        this.idCliente = idCliente;
        this.identificacion = identificacion;
        this.fechaEliminacion = fechaEliminacion;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public LocalDateTime getFechaEliminacion() {
        return fechaEliminacion;
    }

    public void setFechaEliminacion(LocalDateTime fechaEliminacion) {
        this.fechaEliminacion = fechaEliminacion;
    }

    @Override
    public String toString() {
        return "ClienteEliminadoEventDTO{" +
                "idCliente=" + idCliente +
                ", identificacion='" + identificacion + '\'' +
                ", fechaEliminacion=" + fechaEliminacion +
                '}';
    }
}
