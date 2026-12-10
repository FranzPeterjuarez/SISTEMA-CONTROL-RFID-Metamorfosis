package com.metamorfosis.service;

import com.metamorfosis.dto.request.SocioRequest;
import com.metamorfosis.dto.response.SocioResponse;
import com.metamorfosis.entity.Socio;
import com.metamorfosis.entity.SocioMembresia;
import com.metamorfosis.entity.TarjetaRfid;
import com.metamorfosis.exception.BadRequestException;
import com.metamorfosis.exception.ResourceNotFoundException;
import com.metamorfosis.mapper.SocioMapper;
import com.metamorfosis.repository.SocioRepository;
import com.metamorfosis.repository.SocioMembresiaRepository;
import com.metamorfosis.repository.TarjetaRfidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SocioService {

    private final SocioRepository socioRepository;
    private final TarjetaRfidRepository tarjetaRfidRepository;
    private final SocioMembresiaRepository socioMembresiaRepository;
    private final SocioMapper socioMapper;

    public List<SocioResponse> listar(String search, String estado) {
        List<Socio> socios;

        if ((search == null || search.isBlank()) && (estado == null || estado.isBlank())) {
            socios = socioRepository.findAll();
        } else {
            String searchParam = (search != null && !search.isBlank()) ? search : null;
            String estadoParam = (estado != null && !estado.isBlank() && !"Todos".equals(estado)) ? estado : null;
            socios = socioRepository.buscarConFiltros(searchParam, estadoParam);
        }

        return socios.stream().map(this::buildResponse).toList();
    }

    public SocioResponse obtener(Integer id) {
        Socio socio = socioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Socio no encontrado con id: " + id));
        return buildResponse(socio);
    }

    @Transactional
    public SocioResponse crear(SocioRequest request) {
        if (request.getEmail() != null && socioRepository.findAll().stream()
                .anyMatch(s -> request.getEmail().equals(s.getEmail()))) {
            throw new BadRequestException("El email ya esta registrado");
        }

        Socio socio = socioMapper.toEntity(request);
        socio = socioRepository.save(socio);
        return buildResponse(socio);
    }

    @Transactional
    public SocioResponse actualizar(Integer id, SocioRequest request) {
        Socio socio = socioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Socio no encontrado con id: " + id));
        socioMapper.updateEntity(socio, request);
        socio = socioRepository.save(socio);
        return buildResponse(socio);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!socioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Socio no encontrado con id: " + id);
        }
        socioRepository.deleteById(id);
    }

    public List<SocioResponse> listarFrecuentes() {
        return socioRepository.findTopFrecuentes().stream()
                .map(this::buildResponse)
                .toList();
    }

    public List<SocioResponse> listarInactivos() {
        java.time.LocalDateTime limite = java.time.LocalDateTime.now().minusDays(7);
        return socioRepository.findInactivos(limite).stream()
                .map(this::buildResponse)
                .toList();
    }

    private SocioResponse buildResponse(Socio socio) {
        TarjetaRfid tarjeta = tarjetaRfidRepository.findBySocioId(socio.getId()).orElse(null);
        SocioMembresia membresiaActiva = socioMembresiaRepository
                .findBySocioIdAndEstado(socio.getId(), "Activa").orElse(null);
        return socioMapper.toResponse(socio, tarjeta, membresiaActiva);
    }
}
