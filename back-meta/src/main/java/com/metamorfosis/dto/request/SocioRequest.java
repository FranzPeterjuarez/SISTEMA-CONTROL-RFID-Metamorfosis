package com.metamorfosis.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocioRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String email;

    private String telefono;

    private String direccion;

    private LocalDate fechaNacimiento;

    private String genero;

    private String documentoIdentidad;

    @Pattern(regexp = "^(Activo|Vencido|Suspendido)$", message = "Estado debe ser Activo, Vencido o Suspendido")
    private String estado;
}
