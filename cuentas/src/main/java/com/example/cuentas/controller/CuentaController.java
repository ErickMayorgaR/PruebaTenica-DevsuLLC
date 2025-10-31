package com.example.cuentas.controller;

import com.example.cuentas.dto.CuentaRequestDTO;
import com.example.cuentas.dto.CuentaResponseDTO;
import com.example.cuentas.service.CuentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuentas")
public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> crearCuenta(@Valid @RequestBody CuentaRequestDTO requestDTO) {
        CuentaResponseDTO cuenta = cuentaService.crearCuenta(requestDTO);
        return new ResponseEntity<>(cuenta, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> obtenerCuentaPorId(@PathVariable Long id) {
        CuentaResponseDTO cuenta = cuentaService.obtenerCuentaPorId(id);
        return ResponseEntity.ok(cuenta);
    }

    @GetMapping("/numero/{numeroCuenta}")
    public ResponseEntity<CuentaResponseDTO> obtenerCuentaPorNumero(@PathVariable String numeroCuenta) {
        CuentaResponseDTO cuenta = cuentaService.obtenerCuentaPorNumero(numeroCuenta);
        return ResponseEntity.ok(cuenta);
    }

    @GetMapping
    public ResponseEntity<List<CuentaResponseDTO>> obtenerTodasLasCuentas() {
        List<CuentaResponseDTO> cuentas = cuentaService.obtenerTodasLasCuentas();
        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<CuentaResponseDTO>> obtenerCuentasPorCliente(@PathVariable Long idCliente) {
        List<CuentaResponseDTO> cuentas = cuentaService.obtenerCuentasPorCliente(idCliente);
        return ResponseEntity.ok(cuentas);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> actualizarCuenta(
            @PathVariable Long id,
            @Valid @RequestBody CuentaRequestDTO requestDTO) {
        CuentaResponseDTO cuenta = cuentaService.actualizarCuenta(id, requestDTO);
        return ResponseEntity.ok(cuenta);
    }
}
