package com.metamorfosis.controller;

import com.metamorfosis.dto.request.TarjetaRfidRequest;
import com.metamorfosis.dto.response.MensajeResponse;
import com.metamorfosis.dto.response.TarjetaRfidResponse;
import com.metamorfosis.service.TarjetaRfidService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tarjetas-rfid")
@RequiredArgsConstructor
public class TarjetaRfidController {

    private final TarjetaRfidService tarjetaRfidService;

    @GetMapping
    public ResponseEntity<List<TarjetaRfidResponse>> listar() {
        return ResponseEntity.ok(tarjetaRfidService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TarjetaRfidResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(tarjetaRfidService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<TarjetaRfidResponse> crear(@Valid @RequestBody TarjetaRfidRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarjetaRfidService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<TarjetaRfidResponse> actualizar(@PathVariable Integer id, @Valid @RequestBody TarjetaRfidRequest request) {
        return ResponseEntity.ok(tarjetaRfidService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MensajeResponse> eliminar(@PathVariable Integer id) {
        tarjetaRfidService.eliminar(id);
        return ResponseEntity.ok(MensajeResponse.builder()
                .mensaje("Tarjeta RFID eliminada exitosamente")
                .success(true)
                .build());
    }
}
