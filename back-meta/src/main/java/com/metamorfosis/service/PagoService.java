package com.metamorfosis.service;

import com.metamorfosis.dto.request.PagoRequest;
import com.metamorfosis.dto.response.PagoResponse;
import com.metamorfosis.entity.Pago;
import com.metamorfosis.entity.Socio;
import com.metamorfosis.entity.SocioMembresia;
import com.metamorfosis.exception.BadRequestException;
import com.metamorfosis.exception.ResourceNotFoundException;
import com.metamorfosis.mapper.PagoMapper;
import com.metamorfosis.repository.PagoRepository;
import com.metamorfosis.repository.SocioMembresiaRepository;
import com.metamorfosis.repository.SocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final SocioRepository socioRepository;
    private final SocioMembresiaRepository socioMembresiaRepository;
    private final PagoMapper pagoMapper;

    public List<PagoResponse> listar() {
        return pagoRepository.findAll().stream()
                .map(pagoMapper::toResponse)
                .toList();
    }

    public PagoResponse obtener(Integer id) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con id: " + id));
        return pagoMapper.toResponse(pago);
    }

    public List<PagoResponse> listarPorSocio(Integer socioId) {
        return pagoRepository.findBySocioId(socioId).stream()
                .map(pagoMapper::toResponse)
                .toList();
    }

    @Transactional
    public PagoResponse crear(PagoRequest request) {
        Socio socio = socioRepository.findById(request.getSocioId())
                .orElseThrow(() -> new ResourceNotFoundException("Socio no encontrado con id: " + request.getSocioId()));

        SocioMembresia socioMembresia = socioMembresiaRepository.findById(request.getSocioMembresiaId())
                .orElseThrow(() -> new ResourceNotFoundException("Asignacion de membresia no encontrada con id: " + request.getSocioMembresiaId()));

        Pago pago = pagoMapper.toEntity(request);
        pago.setSocio(socio);
        pago.setSocioMembresia(socioMembresia);

        pago = pagoRepository.save(pago);

        socioMembresia.setEstado("Activa");
        socioMembresiaRepository.save(socioMembresia);

        if ("Vencido".equals(socio.getEstado()) || "Suspendido".equals(socio.getEstado())) {
            socio.setEstado("Activo");
            socioRepository.save(socio);
        }

        return pagoMapper.toResponse(pago);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!pagoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pago no encontrado con id: " + id);
        }
        pagoRepository.deleteById(id);
    }
}
