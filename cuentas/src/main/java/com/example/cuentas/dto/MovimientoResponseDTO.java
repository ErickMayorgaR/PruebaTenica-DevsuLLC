package com.example.cuentas.dto;

import com.example.cuentas.domain.Movimiento.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MovimientoResponseDTO {
    
    private Long idMovimiento;
    private Long idCuenta;
    private LocalDateTime fecha;
    private TipoMovimiento tipoMovimiento;
    private BigDecimal valor;
    private BigDecimal saldo;

    // Constructors
    public MovimientoResponseDTO() {
    }

    public MovimientoResponseDTO(Long idMovimiento, Long idCuenta, LocalDateTime fecha, 
                                TipoMovimiento tipoMovimiento, BigDecimal valor, BigDecimal saldo) {
        this.idMovimiento = idMovimiento;
        this.idCuenta = idCuenta;
        this.fecha = fecha;
        this.tipoMovimiento = tipoMovimiento;
        this.valor = valor;
        this.saldo = saldo;
    }

    // Getters and Setters
    public Long getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(Long idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public Long getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(Long idCuenta) {
        this.idCuenta = idCuenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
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

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }
}
