package com.example.cuentas.service;

import com.example.cuentas.domain.Cuenta;
import com.example.cuentas.domain.Cuenta.TipoCuenta;
import com.example.cuentas.dto.ClienteCreadoEventDTO;
import com.example.cuentas.dto.CuentaRequestDTO;
import com.example.cuentas.dto.CuentaResponseDTO;
import com.example.cuentas.exception.DuplicateResourceException;
import com.example.cuentas.exception.ResourceNotFoundException;
import com.example.cuentas.repository.CuentaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CuentaService {

    private static final Logger logger = LoggerFactory.getLogger(CuentaService.class);
    private final CuentaRepository cuentaRepository;

    public CuentaService(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    /**
     * Método público para crear cuenta manualmente (via API REST)
     */
    @Transactional
    public CuentaResponseDTO crearCuenta(CuentaRequestDTO requestDTO) {
        logger.info("Creando cuenta manual con número: {}", requestDTO.getNumeroCuenta());
        
        // Validar que no exista una cuenta con el mismo número
        if (cuentaRepository.existsByNumeroCuenta(requestDTO.getNumeroCuenta())) {
            throw new DuplicateResourceException("Ya existe una cuenta con el número: " + requestDTO.getNumeroCuenta());
        }

        // Usar el método interno común para crear la cuenta
        Cuenta cuenta = crearCuentaInterna(
            requestDTO.getNumeroCuenta(),
            requestDTO.getTipoCuenta(),
            requestDTO.getSaldoInicial(),
            requestDTO.getIdCliente(),
            requestDTO.getEstado() != null ? requestDTO.getEstado() : true
        );

        logger.info("Cuenta {} creada exitosamente para el cliente {}", cuenta.getNumeroCuenta(), cuenta.getIdCliente());
        return convertirAResponseDTO(cuenta);
    }

    /**
     * Método público para crear cuenta automáticamente desde evento RabbitMQ
     */
    @Transactional
    public void crearCuentaParaNuevoCliente(ClienteCreadoEventDTO evento) {
        logger.info("Procesando evento para crear cuenta automática del cliente ID: {}", evento.getIdCliente());
        
        // Generar número de cuenta único
        String numeroCuenta = generarNumeroCuenta();
        
        // Usar el método interno común para crear la cuenta
        Cuenta cuenta = crearCuentaInterna(
            numeroCuenta,
            TipoCuenta.Corriente,       // Tipo por defecto para cuentas automáticas
            BigDecimal.ZERO,          // Saldo inicial por defecto
            evento.getIdCliente(),
            true                       // Estado activo por defecto
        );
        
        logger.info("Cuenta {} creada automáticamente para el cliente {} ({})", 
            cuenta.getNumeroCuenta(), evento.getIdCliente(), evento.getNombre());
    }

    /**
     * Método interno privado que contiene la lógica común de creación de cuentas.
     * Usado tanto para creación manual como automática.
     */
    private Cuenta crearCuentaInterna(String numeroCuenta, TipoCuenta tipoCuenta, 
                                       BigDecimal saldoInicial, Long idCliente, Boolean estado) {
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(numeroCuenta);
        cuenta.setTipoCuenta(tipoCuenta);
        cuenta.setSaldoInicial(saldoInicial);
        cuenta.setIdCliente(idCliente);
        cuenta.setEstado(estado);
        
        return cuentaRepository.save(cuenta);
    }

    // Genera un número de cuenta único basado en timestamp
    private String generarNumeroCuenta() {
        return String.format("%010d", System.currentTimeMillis() % 10000000000L);
    }

    @Transactional(readOnly = true)
    public CuentaResponseDTO obtenerCuentaPorId(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + id));
        return convertirAResponseDTO(cuenta);
    }

    @Transactional(readOnly = true)
    public CuentaResponseDTO obtenerCuentaPorNumero(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con número: " + numeroCuenta));
        return convertirAResponseDTO(cuenta);
    }

    @Transactional(readOnly = true)
    public List<CuentaResponseDTO> obtenerTodasLasCuentas() {
        return cuentaRepository.findAll().stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CuentaResponseDTO> obtenerCuentasPorCliente(Long idCliente) {
        return cuentaRepository.findByIdCliente(idCliente).stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CuentaResponseDTO actualizarCuenta(Long id, CuentaRequestDTO requestDTO) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + id));

        // Validar número de cuenta único si se está cambiando
        if (!cuenta.getNumeroCuenta().equals(requestDTO.getNumeroCuenta())) {
            if (cuentaRepository.existsByNumeroCuenta(requestDTO.getNumeroCuenta())) {
                throw new DuplicateResourceException("Ya existe una cuenta con el número: " + requestDTO.getNumeroCuenta());
            }
            cuenta.setNumeroCuenta(requestDTO.getNumeroCuenta());
        }

        cuenta.setTipoCuenta(requestDTO.getTipoCuenta());
        cuenta.setSaldoInicial(requestDTO.getSaldoInicial());
        cuenta.setIdCliente(requestDTO.getIdCliente());
        
        if (requestDTO.getEstado() != null) {
            cuenta.setEstado(requestDTO.getEstado());
        }

        Cuenta cuentaActualizada = cuentaRepository.save(cuenta);
        return convertirAResponseDTO(cuentaActualizada);
    }

    /**
     * Método para realizar soft delete de todas las cuentas de un cliente.
     * Se invoca cuando se recibe el evento de cliente eliminado.
     */
    @Transactional
    public void desactivarCuentasPorClienteEliminado(Long idCliente) {
        logger.info("Desactivando cuentas del cliente eliminado ID: {}", idCliente);
        
        List<Cuenta> cuentas = cuentaRepository.findByIdCliente(idCliente);
        
        if (cuentas.isEmpty()) {
            logger.warn("No se encontraron cuentas para el cliente ID: {}", idCliente);
            return;
        }
        
        int cuentasDesactivadas = 0;
        for (Cuenta cuenta : cuentas) {
            if (cuenta.getEstado()) {
                cuenta.setEstado(false);
                cuentaRepository.save(cuenta);
                cuentasDesactivadas++;
                logger.info("Cuenta {} desactivada (soft delete)", cuenta.getNumeroCuenta());
            }
        }
        
        logger.info("Total de cuentas desactivadas para el cliente ID {}: {}", idCliente, cuentasDesactivadas);
    }

    // Método auxiliar para convertir entidad a DTO
    private CuentaResponseDTO convertirAResponseDTO(Cuenta cuenta) {
        return new CuentaResponseDTO(
                cuenta.getIdCuenta(),
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(),
                cuenta.getEstado(),
                cuenta.getIdCliente()
        );
    }
}
