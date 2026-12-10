package com.metamorfosis.mapper;

import com.metamorfosis.dto.request.SocioRequest;
import com.metamorfosis.dto.response.SocioResponse;
import com.metamorfosis.entity.Socio;
import com.metamorfosis.entity.SocioMembresia;
import com.metamorfosis.entity.TarjetaRfid;
import org.springframework.stereotype.Component;

@Component
public class SocioMapper {

    public Socio toEntity(SocioRequest request) {
        if (request == null) return null;

        Socio.SocioBuilder builder = Socio.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .telefono(request.getTelefono())
                .direccion(request.getDireccion())
                .fechaNacimiento(request.getFechaNacimiento())
                .genero(request.getGenero())
                .documentoIdentidad(request.getDocumentoIdentidad());

        if (request.getEstado() != null) {
            builder.estado(request.getEstado());
        }

        String nombre = request.getNombre();
        if (nombre != null && !nombre.isBlank()) {
            String[] parts = nombre.trim().split("\\s+");
            if (parts.length >= 2) {
                builder.avatar((parts[0].charAt(0) + String.valueOf(parts[1].charAt(0))).toUpperCase());
            } else {
                builder.avatar(nombre.substring(0, Math.min(2, nombre.length())).toUpperCase());
            }
        }

        return builder.build();
    }

    public void updateEntity(Socio entity, SocioRequest request) {
        if (request == null) return;

        if (request.getNombre() != null) {
            entity.setNombre(request.getNombre());
            String nombre = request.getNombre();
            if (!nombre.isBlank()) {
                String[] parts = nombre.trim().split("\\s+");
                if (parts.length >= 2) {
                    entity.setAvatar((parts[0].charAt(0) + String.valueOf(parts[1].charAt(0))).toUpperCase());
                } else {
                    entity.setAvatar(nombre.substring(0, Math.min(2, nombre.length())).toUpperCase());
                }
            }
        }
        if (request.getEmail() != null) entity.setEmail(request.getEmail());
        if (request.getTelefono() != null) entity.setTelefono(request.getTelefono());
        if (request.getDireccion() != null) entity.setDireccion(request.getDireccion());
        if (request.getFechaNacimiento() != null) entity.setFechaNacimiento(request.getFechaNacimiento());
        if (request.getGenero() != null) entity.setGenero(request.getGenero());
        if (request.getDocumentoIdentidad() != null) entity.setDocumentoIdentidad(request.getDocumentoIdentidad());
        if (request.getEstado() != null) entity.setEstado(request.getEstado());
    }

    public SocioResponse toResponse(Socio socio, TarjetaRfid tarjeta, SocioMembresia membresiaActiva) {
        if (socio == null) return null;

        SocioResponse.SocioResponseBuilder builder = SocioResponse.builder()
                .id(socio.getId())
                .nombre(socio.getNombre())
                .email(socio.getEmail())
                .telefono(socio.getTelefono())
                .direccion(socio.getDireccion())
                .fechaNacimiento(socio.getFechaNacimiento())
                .genero(socio.getGenero())
                .documentoIdentidad(socio.getDocumentoIdentidad())
                .avatar(socio.getAvatar())
                .estado(socio.getEstado())
                .visitas(socio.getVisitas())
                .ultimoAcceso(socio.getUltimoAcceso())
                .creadoEn(socio.getCreadoEn());

        if (tarjeta != null) {
            builder.rfid(tarjeta.getCodigo());
        }

        if (membresiaActiva != null) {
            builder.membresia(membresiaActiva.getMembresia().getNombre());
            builder.fechaFinMembresia(membresiaActiva.getFechaFin());
            builder.estadoMembresia(membresiaActiva.getEstado());
        }

        return builder.build();
    }
}
