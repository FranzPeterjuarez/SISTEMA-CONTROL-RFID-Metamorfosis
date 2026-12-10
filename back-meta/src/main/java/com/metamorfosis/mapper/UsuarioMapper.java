package com.metamorfosis.mapper;

import com.metamorfosis.dto.request.UsuarioRequest;
import com.metamorfosis.dto.response.UsuarioResponse;
import com.metamorfosis.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public Usuario toEntity(UsuarioRequest request) {
        if (request == null) return null;
        return Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .turno(request.getTurno())
                .build();
    }

    public void updateEntity(Usuario entity, UsuarioRequest request) {
        if (request == null) return;
        if (request.getNombre() != null) entity.setNombre(request.getNombre());
        if (request.getEmail() != null) entity.setEmail(request.getEmail());
        if (request.getTurno() != null) entity.setTurno(request.getTurno());
    }

    public UsuarioResponse toResponse(Usuario entity) {
        if (entity == null) return null;
        return UsuarioResponse.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .rol(entity.getRol().getNombre())
                .turno(entity.getTurno())
                .activo(entity.getActivo())
                .ultimoAcceso(entity.getUltimoAcceso())
                .creadoEn(entity.getCreadoEn())
                .build();
    }
}
