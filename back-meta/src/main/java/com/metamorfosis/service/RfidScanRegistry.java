package com.metamorfosis.service;

import com.metamorfosis.dto.response.RfidScanResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Guarda en memoria la ultima lectura RFID procesada y el ultimo contacto del lector fisico.
 * Permite que el frontend consulte periodicamente el resultado del hardware real.
 */
@Component
public class RfidScanRegistry {

    private final AtomicLong sequence = new AtomicLong(0);
    private final AtomicReference<RfidScanResponse> lastScan = new AtomicReference<>();
    private final AtomicReference<LocalDateTime> lastDeviceContact = new AtomicReference<>();

    /** Publica una lectura, asignandole un scanId unico y la marca de tiempo. */
    public RfidScanResponse publish(RfidScanResponse response) {
        response.setScanId(sequence.incrementAndGet());
        response.setScannedAt(LocalDateTime.now().toString());
        lastScan.set(response);
        return response;
    }

    public RfidScanResponse getLastScan() {
        return lastScan.get();
    }

    /** Registra que el dispositivo fisico acaba de comunicarse con el backend. */
    public void touchDevice() {
        lastDeviceContact.set(LocalDateTime.now());
    }

    public LocalDateTime getLastDeviceContact() {
        return lastDeviceContact.get();
    }
}
