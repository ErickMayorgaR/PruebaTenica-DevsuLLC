package com.example.cuentas.service;

import com.example.cuentas.domain.Cuenta;
import com.example.cuentas.domain.Movimiento;
import com.example.cuentas.domain.Movimiento.TipoMovimiento;
import com.example.cuentas.dto.MovimientoRequestDTO;
import com.example.cuentas.dto.MovimientoResponseDTO;
import com.example.cuentas.exception.InsufficientFundsException;
import com.example.cuentas.exception.ResourceNotFoundException;
import com.example.cuentas.repository.CuentaRepository;
import com.example.cuentas.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    public MovimientoService(MovimientoRepository movimientoRepository, 
                            CuentaRepository cuentaRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional
    public MovimientoResponseDTO crearMovimiento(MovimientoRequestDTO requestDTO) {
        // Buscar la cuenta
        Cuenta cuenta = cuentaRepository.findById(requestDTO.getIdCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + requestDTO.getIdCuenta()));

        // Verificar que la cuenta esté activa
        if (!cuenta.getEstado()) {
            throw new IllegalArgumentException("La cuenta está inactiva");
        }

        // Calcular el saldo actual (saldo inicial + suma de movimientos previos)
        List<Movimiento> movimientosPrevios = movimientoRepository.findByCuentaIdCuenta(cuenta.getIdCuenta());
        BigDecimal saldoActual = cuenta.getSaldoInicial();
        if (!movimientosPrevios.isEmpty()) {
            // El saldo del último movimiento es el saldo actual
            saldoActual = movimientosPrevios.get(movimientosPrevios.size() - 1).getSaldo();
        }

        // Calcular el nuevo saldo según el tipo de movimiento
        BigDecimal nuevoSaldo;
        if (requestDTO.getTipoMovimiento() == TipoMovimiento.Deposito) {
            nuevoSaldo = saldoActual.add(requestDTO.getValor());
        } else { // Retiro
            nuevoSaldo = saldoActual.subtract(requestDTO.getValor());
            if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
                throw new InsufficientFundsException("Saldo no disponible");
            }
        }

        // Crear el movimiento
        Movimiento movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setTipoMovimiento(requestDTO.getTipoMovimiento());
        movimiento.setValor(requestDTO.getValor());
        movimiento.setSaldo(nuevoSaldo);

        Movimiento movimientoGuardado = movimientoRepository.save(movimiento);
        return convertirAResponseDTO(movimientoGuardado);
    }

    @Transactional(readOnly = true)
    public MovimientoResponseDTO obtenerMovimientoPorId(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id: " + id));
        return convertirAResponseDTO(movimiento);
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerTodosLosMovimientos() {
        return movimientoRepository.findAll().stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerMovimientosPorCuenta(Long idCuenta) {
        // Verificar que la cuenta existe
        if (!cuentaRepository.existsById(idCuenta)) {
            throw new ResourceNotFoundException("Cuenta no encontrada con id: " + idCuenta);
        }
        
        return movimientoRepository.findByCuentaIdCuenta(idCuenta).stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovimientoResponseDTO actualizarMovimiento(Long id, MovimientoRequestDTO requestDTO) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id: " + id));

        // Si se cambia la cuenta, validar que exista
        if (!movimiento.getCuenta().getIdCuenta().equals(requestDTO.getIdCuenta())) {
            Cuenta nuevaCuenta = cuentaRepository.findById(requestDTO.getIdCuenta())
                    .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + requestDTO.getIdCuenta()));
            movimiento.setCuenta(nuevaCuenta);
        }

        // Recalcular saldo si cambian el tipo o valor
        if (!movimiento.getTipoMovimiento().equals(requestDTO.getTipoMovimiento()) || 
            !movimiento.getValor().equals(requestDTO.getValor())) {
            
            // Obtener movimientos previos para recalcular
            List<Movimiento> movimientosPrevios = movimientoRepository.findByCuentaIdCuenta(movimiento.getCuenta().getIdCuenta());
            BigDecimal saldoAnterior = movimiento.getCuenta().getSaldoInicial();
            
            // Encontrar el saldo antes de este movimiento
            for (Movimiento m : movimientosPrevios) {
                if (m.getIdMovimiento().equals(id)) {
                    break;
                }
                saldoAnterior = m.getSaldo();
            }

            // Calcular nuevo saldo
            BigDecimal nuevoSaldo;
            if (requestDTO.getTipoMovimiento() == TipoMovimiento.Deposito) {
                nuevoSaldo = saldoAnterior.add(requestDTO.getValor());
            } else {
                nuevoSaldo = saldoAnterior.subtract(requestDTO.getValor());
                if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
                    throw new InsufficientFundsException("Saldo no disponible");
                }
            }
            
            movimiento.setSaldo(nuevoSaldo);
        }

        movimiento.setTipoMovimiento(requestDTO.getTipoMovimiento());
        movimiento.setValor(requestDTO.getValor());

        Movimiento movimientoActualizado = movimientoRepository.save(movimiento);
        return convertirAResponseDTO(movimientoActualizado);
    }

    // Método auxiliar para convertir entidad a DTO
    private MovimientoResponseDTO convertirAResponseDTO(Movimiento movimiento) {
        return new MovimientoResponseDTO(
                movimiento.getIdMovimiento(),
                movimiento.getCuenta().getIdCuenta(),
                movimiento.getFecha(),
                movimiento.getTipoMovimiento(),
                movimiento.getValor(),
                movimiento.getSaldo()
        );
    }
}
