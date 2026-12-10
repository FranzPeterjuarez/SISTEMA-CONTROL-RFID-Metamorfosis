package com.metamorfosis.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RfidScanResponse {

    /** Identificador incremental de la lectura (para detectar lecturas nuevas en el frontend). */
    private Long scanId;

    /** UID normalizado de la tarjeta que se acaba de leer. */
    private String uid;

    private boolean success;
    private String status;
    private String name;
    private String membership;
    private String avatar;
    private String time;
    private String reason;
    private String expiresAt;

    /** Fecha y hora exacta de la lectura (formato ISO-8601). */
    private String scannedAt;
}
