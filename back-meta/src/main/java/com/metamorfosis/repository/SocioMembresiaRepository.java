package com.metamorfosis.repository;

import com.metamorfosis.entity.SocioMembresia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SocioMembresiaRepository extends JpaRepository<SocioMembresia, Integer> {

    List<SocioMembresia> findBySocioId(Integer socioId);

    Optional<SocioMembresia> findBySocioIdAndEstado(Integer socioId, String estado);

    @Query("SELECT sm FROM SocioMembresia sm WHERE sm.socio.id = :socioId ORDER BY sm.fechaFin DESC")
    List<SocioMembresia> findUltimasPorSocio(@Param("socioId") Integer socioId);

    @Query("SELECT sm FROM SocioMembresia sm WHERE sm.estado = 'Activa' AND sm.fechaFin < CURRENT_DATE")
    List<SocioMembresia> findVencidas();

    long countByEstado(String estado);

    @Query("SELECT COUNT(sm) FROM SocioMembresia sm WHERE sm.estado = 'Activa' AND sm.fechaFin < :limite")
    long countProximasAVencer(@Param("limite") java.time.LocalDate limite);
}
