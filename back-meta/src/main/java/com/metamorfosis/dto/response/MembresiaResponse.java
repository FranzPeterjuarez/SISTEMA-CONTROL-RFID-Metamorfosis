package com.metamorfosis.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembresiaResponse {

    private Integer id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer duracionDias;
    private String estado;
    private Integer renovaciones;
    private String precioFormateado;
    private String duracionFormateada;
    private LocalDateTime creadoEn;
}
