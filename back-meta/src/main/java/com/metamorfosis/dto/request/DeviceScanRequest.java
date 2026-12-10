package com.metamorfosis.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lectura enviada por el lector fisico RFID (ESP32 + RC522).
 * El campo {@code uid} llega en formato hexadecimal (por ejemplo "A1B2C3D4").
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceScanRequest {

    @NotBlank(message = "El UID de la tarjeta es obligatorio")
    private String uid;

    private String deviceId;
}
