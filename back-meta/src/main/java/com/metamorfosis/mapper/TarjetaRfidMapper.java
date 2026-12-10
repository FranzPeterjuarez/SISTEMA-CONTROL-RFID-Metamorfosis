package com.metamorfosis.mapper;

import com.metamorfosis.dto.request.TarjetaRfidRequest;
import com.metamorfosis.dto.response.TarjetaRfidResponse;
import com.metamorfosis.entity.TarjetaRfid;
import org.springframework.stereotype.Component;

@Component
public class TarjetaRfidMapper {

    public TarjetaRfid toEntity(TarjetaRfidRequest request) {
        if (request == null) return null;
        return TarjetaRfid.builder()
                .uid(request.getUid())
                .codigo(request.getCodigo())
                .build();
    }

    public void updateEntity(TarjetaRfid entity, TarjetaRfidRequest request) {
        if (request == null) return;
        if (request.getUid() != null) entity.setUid(request.getUid());
        if (request.getCodigo() != null) entity.setCodigo(request.getCodigo());
    }

    public TarjetaRfidResponse toResponse(TarjetaRfid entity) {
        if (entity == null) return null;
        TarjetaRfidResponse.TarjetaRfidResponseBuilder builder = TarjetaRfidResponse.builder()
                .id(entity.getId())
                .uid(entity.getUid())
                .codigo(entity.getCodigo())
                .activa(entity.getActiva())
                .asignadaEn(entity.getAsignadaEn())
                .creadoEn(entity.getCreadoEn());

        if (entity.getSocio() != null) {
            builder.socioId(entity.getSocio().getId());
            builder.socioNombre(entity.getSocio().getNombre());
        }

        return builder.build();
    }
}
