package com.metamorfosis.repository;

import com.metamorfosis.entity.Socio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SocioRepository extends JpaRepository<Socio, Integer> {

    List<Socio> findByEstado(String estado);

    @Query("SELECT s FROM Socio s WHERE " +
           "LOWER(s.nombre) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.documentoIdentidad) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Socio> buscar(@Param("search") String search);

    @Query("SELECT s FROM Socio s WHERE " +
           "(:search IS NULL OR LOWER(s.nombre) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:estado IS NULL OR s.estado = :estado)")
    List<Socio> buscarConFiltros(@Param("search") String search, @Param("estado") String estado);

    long countByEstado(String estado);

    @Query("SELECT s FROM Socio s WHERE s.estado = 'Activo' ORDER BY s.visitas DESC")
    List<Socio> findTopFrecuentes();

    @Query("SELECT s FROM Socio s WHERE s.estado = 'Activo' AND " +
           "(s.ultimoAcceso IS NULL OR s.ultimoAcceso < :limite)")
    List<Socio> findInactivos(@Param("limite") java.time.LocalDateTime limite);
}
