package com.metamorfosis.service;

import com.metamorfosis.dto.response.AccessTrendResponse;
import com.metamorfosis.dto.response.AsistenciaResponse;
import com.metamorfosis.dto.response.DashboardStatsResponse;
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
public class DashboardService {

    private final SocioRepository socioRepository;
    private final SocioMembresiaRepository socioMembresiaRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final PagoRepository pagoRepository;
    private final AsistenciaService asistenciaService;

    public List<DashboardStatsResponse> getStats() {
        long sociosActivos = socioRepository.countByEstado("Activo");
        long vencidas = socioMembresiaRepository.countByEstado("Vencida");
        BigDecimal ingresosHoy = pagoRepository.ingresosDelDia(LocalDate.now());

        long asistenciasHoy = asistenciaRepository.countByFecha(LocalDate.now());

        return List.of(
                DashboardStatsResponse.builder().label("Socios activos").value(sociosActivos).delta("+" + asistenciasHoy + " hoy").tone("blue").build(),
                DashboardStatsResponse.builder().label("Ingresos del dia").value(ingresosHoy != null ? "$" + ingresosHoy.intValue() : "$0").delta("+" + (asistenciasHoy > 0 ? asistenciasHoy : 0) + " hoy").tone("green").build(),
                DashboardStatsResponse.builder().label("Membresias vencidas").value(vencidas).delta(vencidas > 0 ? vencidas + " criticas" : "Sin alertas").tone("rose").build(),
                DashboardStatsResponse.builder().label("RFID operativo").value("99.4%").delta("Sincronizado").tone("cyan").build()
        );
    }

    public List<AccessTrendResponse> getAccessTrend() {
        Map<String, String> dayNames = new LinkedHashMap<>();
        dayNames.put("MONDAY", "Lun");
        dayNames.put("TUESDAY", "Mar");
        dayNames.put("WEDNESDAY", "Mie");
        dayNames.put("THURSDAY", "Jue");
        dayNames.put("FRIDAY", "Vie");
        dayNames.put("SATURDAY", "Sab");
        dayNames.put("SUNDAY", "Dom");

        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        List<Object[]> periodData = asistenciaRepository.asistenciasPorPeriodo(monday, sunday);

        Map<LocalDate, Long> dataMap = new HashMap<>();
        for (Object[] row : periodData) {
            LocalDate date = ((java.sql.Date) row[0]).toLocalDate();
            Long count = (Long) row[1];
            dataMap.put(date, count);
        }

        List<AccessTrendResponse> result = new ArrayList<>();
        LocalDate current = monday;
        while (!current.isAfter(sunday)) {
            String dayName = dayNames.getOrDefault(current.getDayOfWeek().name(), current.getDayOfWeek().name().substring(0, 3));
            result.add(AccessTrendResponse.builder()
                    .day(dayName)
                    .value(dataMap.getOrDefault(current, 0L))
                    .build());
            current = current.plusDays(1);
        }

        return result;
    }

    public List<AsistenciaResponse> getRecentAccess() {
        return asistenciaService.listarRecientes(5);
    }
}
