package com.metamorfosis.controller;

import com.metamorfosis.dto.response.AsistenciaResponse;
import com.metamorfosis.service.AsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
@RequiredArgsConstructor
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    @GetMapping
    public ResponseEntity<List<AsistenciaResponse>> listar(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) LocalDate fecha,
            @RequestParam(required = false) String resultado) {
        return ResponseEntity.ok(asistenciaService.listar(search, fecha, resultado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsistenciaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(asistenciaService.obtener(id));
    }
}
