package com.metamorfosis.mapper;

import com.metamorfosis.dto.request.MembresiaRequest;
import com.metamorfosis.dto.response.MembresiaResponse;
import com.metamorfosis.entity.Membresia;
import org.springframework.stereotype.Component;

@Component
public class MembresiaMapper {

    public Membresia toEntity(MembresiaRequest request) {
        if (request == null) return null;
        return Membresia.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precio(request.getPrecio())
                .duracionDias(request.getDuracionDias())
                .build();
    }

    public void updateEntity(Membresia entity, MembresiaRequest request) {
        if (request == null) return;
        if (request.getNombre() != null) entity.setNombre(request.getNombre());
        if (request.getDescripcion() != null) entity.setDescripcion(request.getDescripcion());
        if (request.getPrecio() != null) entity.setPrecio(request.getPrecio());
        if (request.getDuracionDias() != null) entity.setDuracionDias(request.getDuracionDias());
    }

    public MembresiaResponse toResponse(Membresia entity) {
        if (entity == null) return null;

        String duracionText;
        if (entity.getDuracionDias() >= 90) {
            duracionText = (entity.getDuracionDias() / 30) + " meses";
        } else if (entity.getDuracionDias() >= 30) {
            duracionText = "30 dias";
        } else {
            duracionText = entity.getDuracionDias() + " dias";
        }

        return MembresiaResponse.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .precio(entity.getPrecio())
                .duracionDias(entity.getDuracionDias())
                .estado(entity.getEstado())
                .renovaciones(entity.getRenovaciones())
                .precioFormateado("$" + entity.getPrecio().intValue())
                .duracionFormateada(duracionText)
                .creadoEn(entity.getCreadoEn())
                .build();
    }
}
