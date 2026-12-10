package com.metamorfosis.controller;

import com.metamorfosis.dto.request.SocioRequest;
import com.metamorfosis.dto.response.MensajeResponse;
import com.metamorfosis.dto.response.SocioResponse;
import com.metamorfosis.service.SocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/socios")
@RequiredArgsConstructor
public class SocioController {

    private final SocioService socioService;

    @GetMapping
    public ResponseEntity<List<SocioResponse>> listar(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(socioService.listar(search, estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SocioResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(socioService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<SocioResponse> crear(@Valid @RequestBody SocioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(socioService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<SocioResponse> actualizar(@PathVariable Integer id, @Valid @RequestBody SocioRequest request) {
        return ResponseEntity.ok(socioService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MensajeResponse> eliminar(@PathVariable Integer id) {
        socioService.eliminar(id);
        return ResponseEntity.ok(MensajeResponse.builder()
                .mensaje("Socio eliminado exitosamente")
                .success(true)
                .build());
    }

    @GetMapping("/frecuentes")
    public ResponseEntity<List<SocioResponse>> listarFrecuentes() {
        return ResponseEntity.ok(socioService.listarFrecuentes());
    }

    @GetMapping("/inactivos")
    public ResponseEntity<List<SocioResponse>> listarInactivos() {
        return ResponseEntity.ok(socioService.listarInactivos());
    }
}
