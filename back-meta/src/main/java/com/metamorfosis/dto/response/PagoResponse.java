package com.metamorfosis.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoResponse {

    private Integer id;
    private Integer socioId;
    private String socioNombre;
    private String membresiaNombre;
    private BigDecimal monto;
    private String metodoPago;
    private LocalDate fechaPago;
    private String referencia;
    private String estado;
    private LocalDateTime creadoEn;
}
