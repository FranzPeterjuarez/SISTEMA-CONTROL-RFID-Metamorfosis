package com.metamorfosis.service;

import com.fazecast.jSerialComm.SerialPort;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lee el UID de las tarjetas RFID que el ESP32 imprime por el puerto USB (serie)
 * y lo inyecta en el mismo flujo que la lectura manual o por WiFi.
 *
 * Protocolo esperado (una linea por tarjeta):  UID:A1B2C3D4
 * Tambien acepta una linea compuesta solo por hexadecimales (ej: A1B2C3D4).
 */
@Component
@RequiredArgsConstructor
public class SerialRfidListener {

    private static final Logger log = LoggerFactory.getLogger(SerialRfidListener.class);
    private static final Pattern PATRON_UID = Pattern.compile("(?i)UID[:=]\\s*([0-9A-F]{4,32})");
    private static final Pattern PATRON_HEX = Pattern.compile("(?i)^[0-9A-F]{4,32}$");

    private final RfidService rfidService;
    private final RfidScanRegistry scanRegistry;

    @Value("${rfid.serial.enabled:false}")
    private boolean enabled;

    @Value("${rfid.serial.port:}")
    private String puertoConfigurado;

    @Value("${rfid.serial.baud:115200}")
    private int baudRate;

    private volatile boolean running = true;
    private SerialPort puerto;
    private long ultimoLatido = 0;

    @PostConstruct
    public void iniciar() {
        if (!enabled) {
            log.info("[RFID-USB] Lectura por USB deshabilitada (rfid.serial.enabled=false).");
            return;
        }
        Thread hilo = new Thread(this::bucleLectura, "rfid-serial-listener");
        hilo.setDaemon(true);
        hilo.start();
        log.info("[RFID-USB] Escucha por USB iniciada (puerto='{}', baud={}).",
                puertoConfigurado.isBlank() ? "auto" : puertoConfigurado, baudRate);
    }

    @PreDestroy
    public void detener() {
        running = false;
        cerrarPuerto();
    }

    private void bucleLectura() {
        StringBuilder buffer = new StringBuilder();
        while (running) {
            if (puerto == null || !puerto.isOpen()) {
                if (!abrirPuerto()) {
                    pausa(5000);
                    continue;
                }
            }

            // Latido: mientras el puerto USB este abierto, marcar el lector como "en linea".
            long ahora = System.currentTimeMillis();
            if (ahora - ultimoLatido > 10000) {
                scanRegistry.touchDevice();
                ultimoLatido = ahora;
            }

            try {
                byte[] chunk = new byte[128];
                int leidos = puerto.readBytes(chunk, chunk.length);
                for (int i = 0; i < leidos; i++) {
                    char c = (char) (chunk[i] & 0xFF);
                    if (c == '\n') {
                        procesarLinea(buffer.toString());
                        buffer.setLength(0);
                    } else if (c != '\r' && buffer.length() < 128) {
                        buffer.append(c);
                    }
                }
            } catch (Exception e) {
                log.warn("[RFID-USB] Error leyendo el puerto serie: {}", e.getMessage());
                cerrarPuerto();
                pausa(2000);
            }
        }
    }

    private boolean abrirPuerto() {
        List<SerialPort> candidatos = new ArrayList<>();

        // 1) Puerto configurado explicitamente (tiene prioridad).
        if (!puertoConfigurado.isBlank()) {
            candidatos.add(SerialPort.getCommPort(puertoConfigurado.trim()));
        }

        // 2) Resto de puertos, priorizando adaptadores USB-serie (el ESP32 usa CP2102/CH340).
        List<SerialPort> disponibles = new ArrayList<>();
        for (SerialPort p : SerialPort.getCommPorts()) {
            boolean repetido = candidatos.stream()
                    .anyMatch(c -> c.getSystemPortName().equalsIgnoreCase(p.getSystemPortName()));
            if (!repetido) {
                disponibles.add(p);
            }
        }
        disponibles.sort((a, b) -> Integer.compare(puntajeUsb(b), puntajeUsb(a)));
        candidatos.addAll(disponibles);

        log.info("[RFID-USB] Puertos disponibles: {}", nombresDisponibles());
        StringBuilder orden = new StringBuilder();
        for (SerialPort c : candidatos) {
            orden.append(c.getSystemPortName()).append("(score=").append(puntajeUsb(c)).append(") ");
        }
        log.info("[RFID-USB] Orden de intento: {}", orden.toString().trim());

        for (SerialPort candidato : candidatos) {
            try {
                candidato.setComPortParameters(baudRate, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
                candidato.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 1000, 0);
                if (candidato.openPort()) {
                    // Evita que la apertura del puerto reinicie el ESP32 (senales DTR/RTS).
                    try {
                        candidato.clearDTR();
                        candidato.clearRTS();
                    } catch (Exception ignored) {
                        // Algunos adaptadores no exponen DTR/RTS; se ignora.
                    }
                    puerto = candidato;
                    log.info("[RFID-USB] Puerto {} abierto a {} baudios. Esperando tarjetas...",
                            candidato.getSystemPortName(), baudRate);
                    return true;
                }
            } catch (Exception e) {
                log.debug("[RFID-USB] No se pudo abrir {}: {}", candidato.getSystemPortName(), e.getMessage());
            }
        }

        log.warn("[RFID-USB] No se encontro ningun puerto serie disponible {}. Puertos vistos: {}",
                puertoConfigurado.isBlank() ? "(autodeteccion)" : "'" + puertoConfigurado + "'",
                nombresDisponibles());
        return false;
    }

    private void procesarLinea(String linea) {
        String uid = extraerUid(linea);
        if (uid == null) {
            return;
        }
        try {
            scanRegistry.touchDevice();
            log.info("[RFID-USB] Tarjeta detectada: {}", uid);
            rfidService.procesarLectura(uid);
        } catch (Exception e) {
            log.warn("[RFID-USB] No se pudo procesar la lectura '{}': {}", linea, e.getMessage());
        }
    }

    private String extraerUid(String linea) {
        if (linea == null) {
            return null;
        }
        String texto = linea.trim();
        if (texto.isEmpty()) {
            return null;
        }
        Matcher conEtiqueta = PATRON_UID.matcher(texto);
        if (conEtiqueta.find()) {
            return conEtiqueta.group(1).toUpperCase();
        }
        if (PATRON_HEX.matcher(texto).matches()) {
            return texto.toUpperCase();
        }
        return null;
    }

    private String nombresDisponibles() {
        SerialPort[] puertos = SerialPort.getCommPorts();
        if (puertos.length == 0) {
            return "(ninguno)";
        }
        StringBuilder sb = new StringBuilder();
        for (SerialPort p : puertos) {
            sb.append(p.getSystemPortName());
            String desc = p.getPortDescription();
            if (desc != null && !desc.isBlank()) {
                sb.append(" [").append(desc).append(']');
            }
            sb.append(' ');
        }
        return sb.toString().trim();
    }

    /** Puntua un puerto: 1 si parece un adaptador USB-serie (ESP32), 0 si no. */
    private int puntajeUsb(SerialPort p) {
        String desc = ((p.getPortDescription() == null ? "" : p.getPortDescription()) + " "
                + (p.getDescriptivePortName() == null ? "" : p.getDescriptivePortName()))
                .toUpperCase(Locale.ROOT);
        if (desc.contains("CP210") || desc.contains("CH340") || desc.contains("CH341")
                || desc.contains("CH910") || desc.contains("FTDI") || desc.contains("SILICON LABS")
                || desc.contains("USB") || desc.contains("UART")) {
            return 1;
        }
        return 0;
    }

    private void cerrarPuerto() {
        if (puerto != null && puerto.isOpen()) {
            puerto.closePort();
        }
    }

    private void pausa(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
