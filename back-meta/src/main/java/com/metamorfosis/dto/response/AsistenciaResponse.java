package com.metamorfosis.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsistenciaResponse {

    private Integer id;
    private Integer socioId;
    private String nombre;
    private String rfid;
    private LocalDate fecha;
    private LocalTime horaIngreso;
    private String resultado;
    private String motivo;
    private LocalDateTime creadoEn;
}
