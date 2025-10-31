package com.example.cuentas.repository;

import com.example.cuentas.domain.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    
    List<Movimiento> findByCuentaIdCuenta(Long idCuenta);
    
    List<Movimiento> findByCuentaIdCuentaAndFechaBetween(Long idCuenta, LocalDateTime desde, LocalDateTime hasta);
}
