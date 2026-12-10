package com.metamorfosis.controller;

import com.metamorfosis.dto.request.MembresiaRequest;
import com.metamorfosis.dto.response.MembresiaResponse;
import com.metamorfosis.dto.response.MensajeResponse;
import com.metamorfosis.service.MembresiaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membresias")
@RequiredArgsConstructor
public class MembresiaController {

    private final MembresiaService membresiaService;

    @GetMapping
    public ResponseEntity<List<MembresiaResponse>> listar() {
        return ResponseEntity.ok(membresiaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembresiaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(membresiaService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MembresiaResponse> crear(@Valid @RequestBody MembresiaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membresiaService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MembresiaResponse> actualizar(@PathVariable Integer id, @Valid @RequestBody MembresiaRequest request) {
        return ResponseEntity.ok(membresiaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MensajeResponse> eliminar(@PathVariable Integer id) {
        membresiaService.eliminar(id);
        return ResponseEntity.ok(MensajeResponse.builder()
                .mensaje("Membresia eliminada exitosamente")
                .success(true)
                .build());
    }
}
