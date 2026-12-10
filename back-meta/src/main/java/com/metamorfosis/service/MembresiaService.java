package com.metamorfosis.service;

import com.metamorfosis.dto.request.MembresiaRequest;
import com.metamorfosis.dto.response.MembresiaResponse;
import com.metamorfosis.entity.Membresia;
import com.metamorfosis.exception.BadRequestException;
import com.metamorfosis.exception.ResourceNotFoundException;
import com.metamorfosis.mapper.MembresiaMapper;
import com.metamorfosis.repository.MembresiaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MembresiaService {

    private final MembresiaRepository membresiaRepository;
    private final MembresiaMapper membresiaMapper;

    public List<MembresiaResponse> listar() {
        return membresiaRepository.findAll().stream()
                .map(membresiaMapper::toResponse)
                .toList();
    }

    public MembresiaResponse obtener(Integer id) {
        Membresia membresia = membresiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membresia no encontrada con id: " + id));
        return membresiaMapper.toResponse(membresia);
    }

    @Transactional
    public MembresiaResponse crear(MembresiaRequest request) {
        if (membresiaRepository.existsByNombre(request.getNombre())) {
            throw new BadRequestException("Ya existe una membresia con el nombre: " + request.getNombre());
        }
        Membresia membresia = membresiaMapper.toEntity(request);
        membresia = membresiaRepository.save(membresia);
        return membresiaMapper.toResponse(membresia);
    }

    @Transactional
    public MembresiaResponse actualizar(Integer id, MembresiaRequest request) {
        Membresia membresia = membresiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membresia no encontrada con id: " + id));
        membresiaMapper.updateEntity(membresia, request);
        membresia = membresiaRepository.save(membresia);
        return membresiaMapper.toResponse(membresia);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!membresiaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Membresia no encontrada con id: " + id);
        }
        membresiaRepository.deleteById(id);
    }
}
