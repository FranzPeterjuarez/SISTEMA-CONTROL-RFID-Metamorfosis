package com.metamorfosis.controller;

import com.metamorfosis.dto.request.ConfiguracionRequest;
import com.metamorfosis.entity.Configuracion;
import com.metamorfosis.service.ConfiguracionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/configuracion")
@RequiredArgsConstructor
public class ConfiguracionController {

    private final ConfiguracionService configuracionService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodas() {
        return ResponseEntity.ok(configuracionService.obtenerTodas());
    }

    @PutMapping("/{clave}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> actualizar(@PathVariable String clave, @RequestBody Map<String, String> body) {
        configuracionService.actualizar(clave, body.get("valor"));
        return ResponseEntity.ok().build();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> actualizarMultiples(@RequestBody Map<String, String> configs) {
        configuracionService.actualizarMultiples(configs);
        return ResponseEntity.ok().build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Configuracion> crear(@Valid @RequestBody ConfiguracionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(configuracionService.crear(request));
    }
}
