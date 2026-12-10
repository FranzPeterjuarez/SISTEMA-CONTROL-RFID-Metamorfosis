package com.metamorfosis.repository;

import com.metamorfosis.entity.TarjetaRfid;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TarjetaRfidRepository extends JpaRepository<TarjetaRfid, Integer> {
    Optional<TarjetaRfid> findByUid(String uid);
    Optional<TarjetaRfid> findByCodigo(String codigo);
    Optional<TarjetaRfid> findBySocioId(Integer socioId);
    boolean existsByUid(String uid);
    boolean existsByCodigo(String codigo);
}
