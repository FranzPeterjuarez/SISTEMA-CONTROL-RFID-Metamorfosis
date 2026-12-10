package com.metamorfosis.repository;

import com.metamorfosis.entity.Bitacora;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BitacoraRepository extends JpaRepository<Bitacora, Integer> {
    List<Bitacora> findByUsuarioIdOrderByCreadoEnDesc(Integer usuarioId);
    List<Bitacora> findAllByOrderByCreadoEnDesc();
}
