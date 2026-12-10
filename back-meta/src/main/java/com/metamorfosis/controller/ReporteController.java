package com.metamorfosis.controller;

import com.metamorfosis.dto.response.SocioResponse;
import com.metamorfosis.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/asistencias-diarias")
    public ResponseEntity<Map<String, Object>> asistenciasDiarias(
            @RequestParam(required = false) LocalDate fecha) {
        return ResponseEntity.ok(reporteService.asistenciasDiarias(fecha));
    }

    @GetMapping("/asistencias-semanales")
    public ResponseEntity<List<Map<String, Object>>> asistenciasSemanales() {
        return ResponseEntity.ok(reporteService.asistenciasSemanales());
    }

    @GetMapping("/asistencias-mensuales")
    public ResponseEntity<List<Map<String, Object>>> asistenciasMensuales(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getYear()}") int year,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getMonthValue()}") int month) {
        return ResponseEntity.ok(reporteService.asistenciasMensuales(year, month));
    }

    @GetMapping("/ingresos-mensuales")
    public ResponseEntity<List<Map<String, Object>>> ingresosMensuales() {
        return ResponseEntity.ok(reporteService.ingresosMensuales());
    }

    @GetMapping("/usuarios-activos")
    public ResponseEntity<List<SocioResponse>> usuariosActivos() {
        return ResponseEntity.ok(reporteService.usuariosActivos());
    }

    @GetMapping("/usuarios-inactivos")
    public ResponseEntity<List<SocioResponse>> usuariosInactivos() {
        return ResponseEntity.ok(reporteService.usuariosInactivos());
    }

    @GetMapping("/membresias-vencidas")
    public ResponseEntity<List<Map<String, Object>>> membresiasVencidas() {
        return ResponseEntity.ok(reporteService.membresiasVencidas());
    }

    @GetMapping("/dashboard-general")
    public ResponseEntity<Map<String, Object>> dashboardGeneral() {
        return ResponseEntity.ok(reporteService.dashboardGeneral());
    }
}
