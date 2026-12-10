package com.metamorfosis.controller;

import com.metamorfosis.dto.request.PagoRequest;
import com.metamorfosis.dto.response.MensajeResponse;
import com.metamorfosis.dto.response.PagoResponse;
import com.metamorfosis.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @GetMapping
    public ResponseEntity<List<PagoResponse>> listar() {
        return ResponseEntity.ok(pagoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagoResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(pagoService.obtener(id));
    }

    @GetMapping("/socio/{socioId}")
    public ResponseEntity<List<PagoResponse>> listarPorSocio(@PathVariable Integer socioId) {
        return ResponseEntity.ok(pagoService.listarPorSocio(socioId));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<PagoResponse> crear(@Valid @RequestBody PagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoService.crear(request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MensajeResponse> eliminar(@PathVariable Integer id) {
        pagoService.eliminar(id);
        return ResponseEntity.ok(MensajeResponse.builder()
                .mensaje("Pago eliminado exitosamente")
                .success(true)
                .build());
    }
}
