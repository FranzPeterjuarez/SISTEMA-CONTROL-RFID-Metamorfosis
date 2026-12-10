package com.metamorfosis.service;

import com.metamorfosis.dto.request.TarjetaRfidRequest;
import com.metamorfosis.dto.response.TarjetaRfidResponse;
import com.metamorfosis.entity.Socio;
import com.metamorfosis.entity.TarjetaRfid;
import com.metamorfosis.exception.BadRequestException;
import com.metamorfosis.exception.ResourceNotFoundException;
import com.metamorfosis.mapper.TarjetaRfidMapper;
import com.metamorfosis.repository.SocioRepository;
import com.metamorfosis.repository.TarjetaRfidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TarjetaRfidService {

    private final TarjetaRfidRepository tarjetaRfidRepository;
    private final SocioRepository socioRepository;
    private final TarjetaRfidMapper tarjetaRfidMapper;

    @Transactional(readOnly = true)
    public List<TarjetaRfidResponse> listar() {
        return tarjetaRfidRepository.findAll().stream()
                .map(tarjetaRfidMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TarjetaRfidResponse obtener(Integer id) {
        TarjetaRfid tarjeta = tarjetaRfidRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarjeta RFID no encontrada con id: " + id));
        return tarjetaRfidMapper.toResponse(tarjeta);
    }

    @Transactional
    public TarjetaRfidResponse crear(TarjetaRfidRequest request) {
        if (tarjetaRfidRepository.existsByUid(request.getUid())) {
            throw new BadRequestException("El UID de la tarjeta RFID ya existe");
        }
        if (tarjetaRfidRepository.existsByCodigo(request.getCodigo())) {
            throw new BadRequestException("El codigo de la tarjeta RFID ya existe");
        }

        TarjetaRfid tarjeta = tarjetaRfidMapper.toEntity(request);

        if (request.getSocioId() != null) {
            if (tarjetaRfidRepository.findBySocioId(request.getSocioId()).isPresent()) {
                throw new BadRequestException("El socio ya tiene una tarjeta RFID asignada. Edite o elimine la tarjeta existente.");
            }
            Socio socio = socioRepository.findById(request.getSocioId())
                    .orElseThrow(() -> new ResourceNotFoundException("Socio no encontrado con id: " + request.getSocioId()));
            tarjeta.setSocio(socio);
            tarjeta.setAsignadaEn(LocalDateTime.now());
        }

        tarjeta = tarjetaRfidRepository.save(tarjeta);
        return tarjetaRfidMapper.toResponse(tarjeta);
    }

    @Transactional
    public TarjetaRfidResponse actualizar(Integer id, TarjetaRfidRequest request) {
        TarjetaRfid tarjeta = tarjetaRfidRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarjeta RFID no encontrada con id: " + id));

        tarjetaRfidMapper.updateEntity(tarjeta, request);

        if (request.getSocioId() != null) {
            tarjetaRfidRepository.findBySocioId(request.getSocioId())
                    .filter(otra -> !otra.getId().equals(id))
                    .ifPresent(otra -> {
                        throw new BadRequestException("El socio ya tiene otra tarjeta RFID asignada.");
                    });
            Socio socio = socioRepository.findById(request.getSocioId())
                    .orElseThrow(() -> new ResourceNotFoundException("Socio no encontrado con id: " + request.getSocioId()));
            tarjeta.setSocio(socio);
            tarjeta.setAsignadaEn(LocalDateTime.now());
        }

        tarjeta = tarjetaRfidRepository.save(tarjeta);
        return tarjetaRfidMapper.toResponse(tarjeta);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!tarjetaRfidRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tarjeta RFID no encontrada con id: " + id);
        }
        tarjetaRfidRepository.deleteById(id);
    }

    public TarjetaRfid buscarPorUid(String uid) {
        return tarjetaRfidRepository.findByUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("Tarjeta RFID no encontrada con UID: " + uid));
    }
}
