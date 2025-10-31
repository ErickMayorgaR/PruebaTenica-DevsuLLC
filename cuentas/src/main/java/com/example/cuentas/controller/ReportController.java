package com.example.cuentas.controller;

import com.example.cuentas.domain.Cuenta;
import com.example.cuentas.domain.Movimiento;
import com.example.cuentas.repository.CuentaRepository;
import com.example.cuentas.repository.MovimientoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reportes")
public class ReportController {

    private final CuentaRepository cuentaRepo;
    private final MovimientoRepository movimientoRepo;

    public ReportController(CuentaRepository cuentaRepo, MovimientoRepository movimientoRepo) {
        this.cuentaRepo = cuentaRepo;
        this.movimientoRepo = movimientoRepo;
    }

    @GetMapping
    public ResponseEntity<?> estadoCuenta(
            @RequestParam(name = "cliente") Long clienteId,
            @RequestParam(name = "fecha") String rangoFechas) {

        // Parsear el rango de fechas en formato "desde,hasta" o "desde-hasta"
        String[] fechas;
        if (rangoFechas.contains(",")) {
            fechas = rangoFechas.split(",");
        } else {
            // Para el formato con guión, necesitamos encontrar el guión que separa las dos fechas
            // Una fecha en formato yyyy-MM-dd tiene exactamente 10 caracteres
            // Buscamos el guión después del primer bloque de fecha completo
            int separatorIndex = -1;
            if (rangoFechas.length() >= 21) { // Mínimo: yyyy-MM-dd-yyyy-MM-dd (21 chars)
                // El separador debería estar en la posición 10 (después de la primera fecha)
                if (rangoFechas.length() >= 21 && rangoFechas.charAt(10) == '-') {
                    separatorIndex = 10;
                } else if (rangoFechas.contains("T")) {
                    // Si tiene formato con hora, buscar el guión después de la primera fecha completa
                    int firstDateEnd = rangoFechas.indexOf("T");
                    if (firstDateEnd > 0 && rangoFechas.indexOf("-", firstDateEnd) > 0) {
                        separatorIndex = rangoFechas.indexOf("-", firstDateEnd);
                    }
                }
            }
            
            if (separatorIndex > 0) {
                fechas = new String[]{
                    rangoFechas.substring(0, separatorIndex),
                    rangoFechas.substring(separatorIndex + 1)
                };
            } else {
                fechas = new String[0];
            }
        }
        
        if (fechas.length != 2) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Formato de fecha inválido. Use: fecha=desde,hasta o fecha=desde-hasta",
                    "ejemplo", "fecha=2025-01-01,2025-01-31"
            ));
        }

        LocalDateTime desde;
        LocalDateTime hasta;

        try {
            // Intentar parsear como fecha con hora (ISO_LOCAL_DATE_TIME) o solo fecha (yyyy-MM-dd)
            desde = parseDateTime(fechas[0].trim());
            hasta = parseDateTime(fechas[1].trim());
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Formato de fecha inválido",
                    "formato_aceptado", "yyyy-MM-dd o yyyy-MM-ddTHH:mm:ss",
                    "ejemplo", "fecha=2025-01-01,2025-01-31"
            ));
        }

        // Validar que la fecha desde sea menor o igual a la fecha hasta
        if (desde.isAfter(hasta)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "La fecha de inicio debe ser anterior o igual a la fecha fin"
            ));
        }

        // Buscar cuentas del cliente
        List<Cuenta> cuentas = cuentaRepo.findByIdCliente(clienteId);

        if (cuentas.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "mensaje", "No se encontraron cuentas para el cliente especificado",
                    "clienteId", clienteId,
                    "fechaDesde", desde.toString(),
                    "fechaHasta", hasta.toString(),
                    "cuentas", Collections.emptyList()
            ));
        }

        // Construir reporte detallado
        List<Map<String, Object>> cuentasDetalle = cuentas.stream().map(cuenta -> {
            Map<String, Object> cuentaMap = new LinkedHashMap<>();
            
            // Información de la cuenta
            cuentaMap.put("numeroCuenta", cuenta.getNumeroCuenta());
            cuentaMap.put("tipoCuenta", cuenta.getTipoCuenta());
            cuentaMap.put("estado", cuenta.getEstado() ? "Activa" : "Inactiva");
            cuentaMap.put("saldoInicial", cuenta.getSaldoInicial());
            
            // Obtener movimientos en el rango de fechas
            List<Movimiento> movimientos = movimientoRepo.findByCuentaIdCuentaAndFechaBetween(
                    cuenta.getIdCuenta(), desde, hasta);
            
            // Calcular saldo actual (último saldo registrado en movimientos o saldo inicial)
            BigDecimal saldoActual;
            if (!movimientos.isEmpty()) {
                // Ordenar por fecha descendente y tomar el último saldo
                movimientos.sort(Comparator.comparing(Movimiento::getFecha).reversed());
                saldoActual = movimientos.get(0).getSaldo();
                movimientos.sort(Comparator.comparing(Movimiento::getFecha)); // Reordenar ascendente para respuesta
            } else {
                saldoActual = cuenta.getSaldoInicial();
            }
            
            cuentaMap.put("saldoActual", saldoActual);
            
            // Detalle de movimientos
            List<Map<String, Object>> movimientosDetalle = movimientos.stream()
                    .map(mov -> {
                        Map<String, Object> movMap = new LinkedHashMap<>();
                        movMap.put("fecha", mov.getFecha().toString());
                        movMap.put("tipoMovimiento", mov.getTipoMovimiento());
                        movMap.put("valor", mov.getValor());
                        movMap.put("saldoResultante", mov.getSaldo());
                        return movMap;
                    })
                    .collect(Collectors.toList());
            
            cuentaMap.put("movimientos", movimientosDetalle);
            cuentaMap.put("cantidadMovimientos", movimientosDetalle.size());
            
            return cuentaMap;
        }).collect(Collectors.toList());

        // Respuesta final
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("reporte", "Estado de Cuenta");
        response.put("clienteId", clienteId);
        response.put("fechaDesde", desde.toString());
        response.put("fechaHasta", hasta.toString());
        response.put("fechaGeneracion", LocalDateTime.now().toString());
        response.put("totalCuentas", cuentas.size());
        response.put("cuentas", cuentasDetalle);

        return ResponseEntity.ok(response);
    }

    /**
     * Parsea una fecha que puede venir en formato yyyy-MM-dd o yyyy-MM-ddTHH:mm:ss
     */
    private LocalDateTime parseDateTime(String fecha) {
        if (fecha.contains("T")) {
            // Formato con hora
            return LocalDateTime.parse(fecha);
        } else {
            // Solo fecha, establecer hora a inicio del día
            return LocalDateTime.parse(fecha + "T00:00:00");
        }
    }
}
