package com.metamorfosis.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocioResponse {

    private Integer id;
    private String nombre;
    private String email;
    private String telefono;
    private String direccion;
    private LocalDate fechaNacimiento;
    private String genero;
    private String documentoIdentidad;
    private String avatar;
    private String estado;
    private Integer visitas;
    private LocalDateTime ultimoAcceso;
    private String rfid;
    private String membresia;
    private LocalDate fechaFinMembresia;
    private String estadoMembresia;
    private LocalDateTime creadoEn;
}
