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
public class RfidScanRequest {

    @NotBlank(message = "El codigo o UID de la tarjeta RFID es obligatorio")
    private String rfidCode;
}
