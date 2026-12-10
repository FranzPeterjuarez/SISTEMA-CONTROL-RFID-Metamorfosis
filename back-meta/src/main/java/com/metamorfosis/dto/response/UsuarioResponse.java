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
public class UsuarioResponse {

    private Integer id;
    private String nombre;
    private String email;
    private String rol;
    private String turno;
    private Boolean activo;
    private LocalDateTime ultimoAcceso;
    private LocalDateTime creadoEn;
}
