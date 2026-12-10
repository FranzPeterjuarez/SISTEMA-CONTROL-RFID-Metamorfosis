package com.metamorfosis.service;

import com.metamorfosis.dto.request.ConfiguracionRequest;
import com.metamorfosis.entity.Configuracion;
import com.metamorfosis.exception.BadRequestException;
import com.metamorfosis.exception.ResourceNotFoundException;
import com.metamorfosis.repository.ConfiguracionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConfiguracionService {

    private final ConfiguracionRepository configuracionRepository;

    public Map<String, Object> obtenerTodas() {
        List<Configuracion> configs = configuracionRepository.findAll();
        Map<String, Object> result = new HashMap<>();
        for (Configuracion c : configs) {
            result.put(c.getClave(), parseValor(c.getValor()));
        }
        return result;
    }

    @Transactional
    public void actualizar(String clave, String valor) {
        Configuracion config = configuracionRepository.findByClave(clave)
                .orElseThrow(() -> new ResourceNotFoundException("Configuracion no encontrada: " + clave));
        config.setValor(valor);
        configuracionRepository.save(config);
    }

    @Transactional
    public void actualizarMultiples(Map<String, String> configs) {
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            Configuracion config = configuracionRepository.findByClave(entry.getKey())
                    .orElseGet(() -> Configuracion.builder()
                            .clave(entry.getKey())
                            .valor(entry.getValue())
                            .build());
            config.setValor(entry.getValue());
            configuracionRepository.save(config);
        }
    }

    @Transactional
    public Configuracion crear(ConfiguracionRequest request) {
        if (configuracionRepository.existsByClave(request.getClave())) {
            throw new BadRequestException("La clave de configuracion ya existe: " + request.getClave());
        }
        Configuracion config = Configuracion.builder()
                .clave(request.getClave())
                .valor(request.getValor())
                .descripcion(request.getDescripcion())
                .build();
        return configuracionRepository.save(config);
    }

    private Object parseValor(String valor) {
        if ("true".equalsIgnoreCase(valor) || "false".equalsIgnoreCase(valor)) {
            return Boolean.parseBoolean(valor);
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return valor;
        }
    }
}
