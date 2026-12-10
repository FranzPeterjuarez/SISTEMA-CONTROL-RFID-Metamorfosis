package com.metamorfosis.service;

import com.metamorfosis.dto.response.AsistenciaResponse;
import com.metamorfosis.entity.Asistencia;
import com.metamorfosis.exception.ResourceNotFoundException;
import com.metamorfosis.repository.AsistenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;

    public List<AsistenciaResponse> listar(String search, LocalDate fecha, String resultado) {
        String searchParam = (search != null && !search.isBlank()) ? search : null;
        String resultadoParam = (resultado != null && !resultado.isBlank() && !"Todos".equals(resultado)) ? resultado : null;

        List<Asistencia> asistencias = asistenciaRepository.buscarConFiltros(searchParam, fecha, resultadoParam);
        return asistencias.stream().map(this::toResponse).toList();
    }

    public AsistenciaResponse obtener(Integer id) {
        Asistencia asistencia = asistenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asistencia no encontrada con id: " + id));
        return toResponse(asistencia);
    }

    public List<AsistenciaResponse> listarRecientes(int limit) {
        return asistenciaRepository.findAllOrdered().stream()
                .limit(limit)
                .map(this::toResponse)
                .toList();
    }

    private AsistenciaResponse toResponse(Asistencia a) {
        return AsistenciaResponse.builder()
                .id(a.getId())
                .socioId(a.getSocio().getId())
                .nombre(a.getSocio().getNombre())
                .rfid(a.getTarjetaRfid() != null ? a.getTarjetaRfid().getCodigo() : null)
                .fecha(a.getFecha())
                .horaIngreso(a.getHoraIngreso())
                .resultado(a.getResultado())
                .motivo(a.getMotivo())
                .creadoEn(a.getCreadoEn())
                .build();
    }
}
