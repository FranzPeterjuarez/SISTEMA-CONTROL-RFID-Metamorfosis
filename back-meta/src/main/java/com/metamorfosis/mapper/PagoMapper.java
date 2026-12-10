package com.metamorfosis.mapper;

import com.metamorfosis.dto.request.PagoRequest;
import com.metamorfosis.dto.response.PagoResponse;
import com.metamorfosis.entity.Pago;
import org.springframework.stereotype.Component;

@Component
public class PagoMapper {

    public Pago toEntity(PagoRequest request) {
        if (request == null) return null;
        return Pago.builder()
                .monto(request.getMonto())
                .metodoPago(request.getMetodoPago() != null ? request.getMetodoPago() : "Efectivo")
                .fechaPago(request.getFechaPago() != null ? request.getFechaPago() : java.time.LocalDate.now())
                .referencia(request.getReferencia())
                .build();
    }

    public PagoResponse toResponse(Pago entity) {
        if (entity == null) return null;

        PagoResponse.PagoResponseBuilder builder = PagoResponse.builder()
                .id(entity.getId())
                .socioId(entity.getSocio().getId())
                .socioNombre(entity.getSocio().getNombre())
                .monto(entity.getMonto())
                .metodoPago(entity.getMetodoPago())
                .fechaPago(entity.getFechaPago())
                .referencia(entity.getReferencia())
                .estado(entity.getEstado())
                .creadoEn(entity.getCreadoEn());

        if (entity.getSocioMembresia() != null && entity.getSocioMembresia().getMembresia() != null) {
            builder.membresiaNombre(entity.getSocioMembresia().getMembresia().getNombre());
        }

        return builder.build();
    }
}
