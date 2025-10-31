package com.example.cuentas.controller;

import com.example.cuentas.dto.MovimientoRequestDTO;
import com.example.cuentas.dto.MovimientoResponseDTO;
import com.example.cuentas.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @PostMapping
    public ResponseEntity<MovimientoResponseDTO> crearMovimiento(@Valid @RequestBody MovimientoRequestDTO requestDTO) {
        MovimientoResponseDTO movimiento = movimientoService.crearMovimiento(requestDTO);
        return new ResponseEntity<>(movimiento, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> obtenerMovimientoPorId(@PathVariable Long id) {
        MovimientoResponseDTO movimiento = movimientoService.obtenerMovimientoPorId(id);
        return ResponseEntity.ok(movimiento);
    }

    @GetMapping
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerTodosLosMovimientos() {
        List<MovimientoResponseDTO> movimientos = movimientoService.obtenerTodosLosMovimientos();
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/cuenta/{idCuenta}")
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerMovimientosPorCuenta(@PathVariable Long idCuenta) {
        List<MovimientoResponseDTO> movimientos = movimientoService.obtenerMovimientosPorCuenta(idCuenta);
        return ResponseEntity.ok(movimientos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> actualizarMovimiento(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoRequestDTO requestDTO) {
        MovimientoResponseDTO movimiento = movimientoService.actualizarMovimiento(id, requestDTO);
        return ResponseEntity.ok(movimiento);
    }

}
