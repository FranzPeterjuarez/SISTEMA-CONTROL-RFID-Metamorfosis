package com.metamorfosis.controller;

import com.metamorfosis.dto.request.DeviceScanRequest;
import com.metamorfosis.dto.request.RfidScanRequest;
import com.metamorfosis.dto.response.RfidScanResponse;
import com.metamorfosis.exception.UnauthorizedException;
import com.metamorfosis.service.RfidScanRegistry;
import com.metamorfosis.service.RfidService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/rfid")
@RequiredArgsConstructor
public class RfidController {

    private final RfidService rfidService;
    private final RfidScanRegistry scanRegistry;

    @Value("${rfid.device-key:}")
    private String deviceKey;

    /**
     * Lectura fisica enviada por el ESP32 + RC522.
     * Endpoint publico protegido con la clave compartida del dispositivo (cabecera X-Device-Key).
     */
    @PostMapping("/device/scan")
    public ResponseEntity<RfidScanResponse> deviceScan(
            @RequestHeader(value = "X-Device-Key", required = false) String deviceKeyHeader,
            @Valid @RequestBody DeviceScanRequest request) {

        if (deviceKey != null && !deviceKey.isBlank() && !deviceKey.equals(deviceKeyHeader)) {
            throw new UnauthorizedException("Dispositivo RFID no autorizado (X-Device-Key invalido).");
        }

        scanRegistry.touchDevice();
        return ResponseEntity.ok(rfidService.procesarLectura(request.getUid()));
    }

    /** Captura manual desde el frontend (para pruebas o respaldo sin hardware). */
    @PostMapping("/scan")
    public ResponseEntity<RfidScanResponse> scan(@Valid @RequestBody RfidScanRequest request) {
        return ResponseEntity.ok(rfidService.procesarLectura(request.getRfidCode()));
    }

    /** Ultima lectura procesada, consultada periodicamente por el frontend. */
    @GetMapping("/last-scan")
    public ResponseEntity<RfidScanResponse> lastScan() {
        return ResponseEntity.ok(rfidService.ultimaLectura());
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        LocalDateTime ultimoContacto = scanRegistry.getLastDeviceContact();
        boolean deviceConnected = ultimoContacto != null
                && Duration.between(ultimoContacto, LocalDateTime.now()).getSeconds() < 30;

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", deviceConnected ? "Lector fisico en linea" : "Operacion estable");
        body.put("deviceConnected", deviceConnected);
        body.put("puerto", deviceConnected ? "ESP32-RC522" : "Sin dispositivo");
        body.put("sincronizacion", "Activa");
        body.put("ultimoChequeo", ultimoContacto != null ? ultimoContacto.toString() : "Sin lecturas");
        return ResponseEntity.ok(body);
    }
}
