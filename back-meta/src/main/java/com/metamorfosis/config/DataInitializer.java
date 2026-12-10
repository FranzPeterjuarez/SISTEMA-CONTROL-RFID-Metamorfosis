package com.metamorfosis.config;

import com.metamorfosis.entity.Role;
import com.metamorfosis.entity.Usuario;
import com.metamorfosis.repository.RoleRepository;
import com.metamorfosis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        corregirTiposColumna();

        if (roleRepository.count() == 0) {
            log.info("Inicializando roles...");
            roleRepository.save(Role.builder().nombre("ADMIN").descripcion("Administrador del sistema").activo(true).build());
            roleRepository.save(Role.builder().nombre("RECEPCIONISTA").descripcion("Recepcionista").activo(true).build());
            roleRepository.save(Role.builder().nombre("ENTRENADOR").descripcion("Entrenador").activo(true).build());
        }

        String password = passwordEncoder.encode("metamorfosis-2026");
        Role adminRole = roleRepository.findByNombre("ADMIN").orElseThrow();
        Role recepRole = roleRepository.findByNombre("RECEPCIONISTA").orElseThrow();
        Role entrenadorRole = roleRepository.findByNombre("ENTRENADOR").orElseThrow();

        crearOActualizarUsuario("Admin Metamorfosis", "admin@metamorfosis.local", password, adminRole, "06:00 - 22:00");
        crearOActualizarUsuario("Carlos Recepcion", "recepcion@metamorfosis.local", password, recepRole, "06:00 - 14:00");
        crearOActualizarUsuario("Laura Entrenadora", "entrenador@metamorfosis.local", password, entrenadorRole, "08:00 - 18:00");
    }

    private void corregirTiposColumna() {
        String[] tablas = {"socios", "usuarios", "asistencias", "pagos", "membresias", "socio_membresias", "tarjetas_rfid", "configuraciones", "bitacora", "roles"};
        for (String tabla : tablas) {
            try {
                var columnas = jdbcTemplate.queryForList(
                    "SELECT column_name, data_type FROM information_schema.columns WHERE table_name = ? AND data_type = 'bytea'",
                    tabla
                );
                for (var col : columnas) {
                    String colName = (String) col.get("column_name");
                    log.warn("Corrigiendo columna {}.{} de bytea a varchar(255)...", tabla, colName);
                    jdbcTemplate.execute("ALTER TABLE " + tabla + " ALTER COLUMN " + colName + " TYPE VARCHAR(255) USING " + colName + "::varchar");
                }
            } catch (Exception e) {
                log.debug("No hay columnas bytea en tabla {}: {}", tabla, e.getMessage());
            }
        }
    }

    private void crearOActualizarUsuario(String nombre, String email, String password, Role rol, String turno) {
        var opt = usuarioRepository.findByEmail(email);
        if (opt.isEmpty()) {
            usuarioRepository.save(Usuario.builder()
                    .nombre(nombre).email(email).passwordHash(password)
                    .rol(rol).activo(true).turno(turno).build());
            log.info("Creado usuario: {}", email);
        } else {
            Usuario u = opt.get();
            if (!passwordEncoder.matches("metamorfosis-2026", u.getPassword())) {
                u.setPasswordHash(password);
                u.setNombre(nombre);
                u.setRol(rol);
                u.setTurno(turno);
                u.setActivo(true);
                usuarioRepository.save(u);
                log.info("Actualizado hash de: {}", email);
            }
        }
    }
}
