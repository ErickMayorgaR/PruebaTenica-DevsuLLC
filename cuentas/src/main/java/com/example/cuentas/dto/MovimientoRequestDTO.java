package com.example.cuentas.dto;

import com.example.cuentas.domain.Movimiento.TipoMovimiento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class MovimientoRequestDTO {
    
    @NotNull(message = "El ID de la cuenta es obligatorio")
    private Long idCuenta;
    
    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimiento tipoMovimiento;
    
    @NotNull(message = "El valor es obligatorio")
    @DecimalMin(value = "0.01", message = "El valor debe ser mayor a 0")
    private BigDecimal valor;

    // Constructors
    public MovimientoRequestDTO() {
    }

    public MovimientoRequestDTO(Long idCuenta, TipoMovimiento tipoMovimiento, BigDecimal valor) {
        this.idCuenta = idCuenta;
        this.tipoMovimiento = tipoMovimiento;
        this.valor = valor;
    }

    // Getters and Setters
    public Long getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(Long idCuenta) {
        this.idCuenta = idCuenta;
    }

    public TipoMovimiento getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(TipoMovimiento tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
}
