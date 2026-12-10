package com.metamorfosis.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarjetaRfidResponse {

    private Integer id;
    private String uid;
    private String codigo;
    private Integer socioId;
    private String socioNombre;
    private Boolean activa;
    private LocalDateTime asignadaEn;
    private LocalDateTime creadoEn;
}
