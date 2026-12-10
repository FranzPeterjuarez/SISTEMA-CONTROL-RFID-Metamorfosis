package com.metamorfosis.service;

import com.metamorfosis.dto.response.AsistenciaResponse;
import com.metamorfosis.dto.response.SocioResponse;
import com.metamorfosis.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final AsistenciaRepository asistenciaRepository;
    private final PagoRepository pagoRepository;
    private final SocioRepository socioRepository;
    private final SocioMembresiaRepository socioMembresiaRepository;
    private final SocioService socioService;
    private final AsistenciaService asistenciaService;

    public Map<String, Object> asistenciasDiarias(LocalDate fecha) {
        LocalDate date = fecha != null ? fecha : LocalDate.now();
        long total = asistenciaRepository.countByFecha(date);
        long permitidos = asistenciaRepository.countPermitidosEnPeriodo(date, date);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("fecha", date.toString());
        result.put("total", total);
        result.put("permitidos", permitidos);
        result.put("denegados", total - permitidos);
        return result;
    }

    public List<Map<String, Object>> asistenciasSemanales() {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        List<Object[]> data = asistenciaRepository.asistenciasPorPeriodo(monday, sunday);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] row : data) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("fecha", row[0].toString());
            item.put("total", row[1]);
            result.add(item);
        }
        return result;
    }

    public List<Map<String, Object>> asistenciasMensuales(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Object[]> data = asistenciaRepository.asistenciasPorPeriodo(start, end);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] row : data) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("fecha", row[0].toString());
            item.put("total", row[1]);
            result.add(item);
        }
        return result;
    }

    public List<Map<String, Object>> ingresosMensuales() {
        List<Object[]> data = pagoRepository.ingresosMensuales();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] row : data) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("mes", row[0].toString());
            item.put("total", row[1]);
            result.add(item);
        }
        return result;
    }

    public List<SocioResponse> usuariosActivos() {
        return socioRepository.findByEstado("Activo").stream()
                .map(s -> {
                    SocioResponse sr = new SocioResponse();
                    sr.setId(s.getId());
                    sr.setNombre(s.getNombre());
                    sr.setEmail(s.getEmail());
                    sr.setVisitas(s.getVisitas());
                    sr.setUltimoAcceso(s.getUltimoAcceso());
                    sr.setEstado(s.getEstado());
                    return sr;
                })
                .toList();
    }

    public List<SocioResponse> usuariosInactivos() {
        java.time.LocalDateTime limite = java.time.LocalDateTime.now().minusDays(7);
        return socioRepository.findInactivos(limite).stream()
                .map(s -> {
                    SocioResponse sr = new SocioResponse();
                    sr.setId(s.getId());
                    sr.setNombre(s.getNombre());
                    sr.setEmail(s.getEmail());
                    sr.setVisitas(s.getVisitas());
                    sr.setUltimoAcceso(s.getUltimoAcceso());
                    sr.setEstado(s.getEstado());
                    return sr;
                })
                .toList();
    }

    public List<Map<String, Object>> membresiasVencidas() {
        var vencidas = socioMembresiaRepository.findVencidas();
        return vencidas.stream().map(sm -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("socioId", sm.getSocio().getId());
            item.put("socioNombre", sm.getSocio().getNombre());
            item.put("membresia", sm.getMembresia().getNombre());
            item.put("fechaFin", sm.getFechaFin().toString());
            return item;
        }).toList();
    }

    public Map<String, Object> dashboardGeneral() {
        long totalSocios = socioRepository.count();
        long sociosActivos = socioRepository.countByEstado("Activo");
        long vencidas = socioMembresiaRepository.countByEstado("Vencida");
        long asistenciasHoy = asistenciaRepository.countByFecha(LocalDate.now());
        BigDecimal ingresosHoy = pagoRepository.ingresosDelDia(LocalDate.now());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSocios", totalSocios);
        result.put("sociosActivos", sociosActivos);
        result.put("membresiasVencidas", vencidas);
        result.put("asistenciasHoy", asistenciasHoy);
        result.put("ingresosHoy", ingresosHoy != null ? ingresosHoy : BigDecimal.ZERO);
        return result;
    }
}
