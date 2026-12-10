package com.metamorfosis.service;

import com.metamorfosis.dto.response.RfidScanResponse;
import com.metamorfosis.entity.*;
import com.metamorfosis.repository.AsistenciaRepository;
import com.metamorfosis.repository.SocioMembresiaRepository;
import com.metamorfosis.repository.TarjetaRfidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RfidService {

    private final TarjetaRfidRepository tarjetaRfidRepository;
    private final SocioMembresiaRepository socioMembresiaRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final RfidScanRegistry scanRegistry;

    /**
     * Procesa una lectura RFID (del lector fisico o de una captura manual),
     * registra la asistencia y deja disponible el resultado para el frontend.
     */
    @Transactional
    public RfidScanResponse procesarLectura(String rfidCode) {
        String uid = normalizarUid(rfidCode);
        String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        TarjetaRfid tarjeta = buscarTarjeta(rfidCode, uid);

        if (tarjeta == null || !Boolean.TRUE.equals(tarjeta.getActiva())) {
            return scanRegistry.publish(RfidScanResponse.builder()
                    .uid(uid)
                    .success(false)
                    .status("Denegado")
                    .name("Tarjeta no registrada")
                    .membership("Sin asociacion")
                    .avatar("??")
                    .time(timestamp)
                    .reason("RFID no encontrado en la base de datos. Registre la tarjeta en la seccion Tarjetas RFID.")
                    .build());
        }

        Socio socio = tarjeta.getSocio();
        if (socio == null) {
            return scanRegistry.publish(RfidScanResponse.builder()
                    .uid(tarjeta.getUid())
                    .success(false)
                    .status("Denegado")
                    .name("Sin socio asignado")
                    .membership("Sin asociacion")
                    .avatar("??")
                    .time(timestamp)
                    .reason("La tarjeta RFID no esta asignada a ningun socio.")
                    .build());
        }

        Optional<SocioMembresia> membresiaActiva = socioMembresiaRepository
                .findBySocioIdAndEstado(socio.getId(), "Activa");

        boolean membresiaValida = membresiaActiva.isPresent()
                && !membresiaActiva.get().getFechaFin().isBefore(LocalDate.now());

        String resultado;
        String motivo;
        boolean success;

        if ("Suspendido".equals(socio.getEstado())) {
            resultado = "Denegado";
            motivo = "Acceso suspendido. Contacte al administrador.";
            success = false;
        } else if (!membresiaValida) {
            resultado = "Denegado";
            motivo = "Membresia no apta para ingreso.";
            success = false;
        } else {
            resultado = "Permitido";
            motivo = "Membresia validada correctamente.";
            success = true;
        }

        Asistencia asistencia = Asistencia.builder()
                .socio(socio)
                .tarjetaRfid(tarjeta)
                .fecha(LocalDate.now())
                .horaIngreso(LocalTime.now())
                .resultado(resultado)
                .motivo(motivo)
                .build();
        asistenciaRepository.save(asistencia);

        String avatar = socio.getAvatar() != null ? socio.getAvatar() : "??";

        String expiresAt = membresiaActiva
                .filter(sm -> sm.getFechaFin() != null)
                .map(sm -> sm.getFechaFin().toString())
                .orElse(null);

        return scanRegistry.publish(RfidScanResponse.builder()
                .uid(tarjeta.getUid())
                .success(success)
                .status(resultado)
                .name(socio.getNombre())
                .membership(membresiaActiva.map(sm -> sm.getMembresia().getNombre()).orElse("Sin membresia"))
                .avatar(avatar)
                .time(timestamp)
                .reason(motivo)
                .expiresAt(expiresAt)
                .build());
    }

    public RfidScanResponse ultimaLectura() {
        return scanRegistry.getLastScan();
    }

    /**
     * Busca la tarjeta por UID o codigo. Primero intenta coincidencias exactas y,
     * como respaldo, compara los UID normalizados para tolerar formatos con separadores.
     */
    private TarjetaRfid buscarTarjeta(String rfidCode, String uidNormalizado) {
        Optional<TarjetaRfid> directa = tarjetaRfidRepository.findByUid(rfidCode)
                .or(() -> tarjetaRfidRepository.findByCodigo(rfidCode))
                .or(() -> tarjetaRfidRepository.findByUid(uidNormalizado));

        if (directa.isPresent()) {
            return directa.get();
        }

        return tarjetaRfidRepository.findAll().stream()
                .filter(t -> normalizarUid(t.getUid()).equals(uidNormalizado))
                .findFirst()
                .orElse(null);
    }

    /** Normaliza un UID: mayusculas y solo caracteres hexadecimales (sin ":" ni espacios). */
    public static String normalizarUid(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.trim().toUpperCase().replaceAll("[^0-9A-F]", "");
        return limpio.isEmpty() ? valor.trim().toUpperCase() : limpio;
    }
}
