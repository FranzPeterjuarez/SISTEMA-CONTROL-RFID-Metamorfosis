package com.metamorfosis.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarjetaRfidRequest {

    @NotBlank(message = "El UID de la tarjeta RFID es obligatorio")
    private String uid;

    @NotBlank(message = "El codigo de la tarjeta RFID es obligatorio")
    private String codigo;

    private Integer socioId;
}
