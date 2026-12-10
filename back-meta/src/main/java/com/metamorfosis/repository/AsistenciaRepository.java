package com.metamorfosis.repository;

import com.metamorfosis.entity.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    List<Asistencia> findByFecha(LocalDate fecha);

    List<Asistencia> findBySocioIdOrderByCreadoEnDesc(Integer socioId);

    Optional<Asistencia> findTopBySocioIdOrderByCreadoEnDesc(Integer socioId);

    @Query("SELECT a FROM Asistencia a WHERE " +
           "(:search IS NULL OR LOWER(a.socio.nombre) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:fecha IS NULL OR a.fecha = :fecha) AND " +
           "(:resultado IS NULL OR a.resultado = :resultado) " +
           "ORDER BY a.fecha DESC, a.horaIngreso DESC")
    List<Asistencia> buscarConFiltros(@Param("search") String search,
                                      @Param("fecha") LocalDate fecha,
                                      @Param("resultado") String resultado);

    @Query("SELECT a FROM Asistencia a ORDER BY a.fecha DESC, a.horaIngreso DESC")
    List<Asistencia> findAllOrdered();

    @Query("SELECT FUNCTION('DATE_TRUNC', 'day', a.fecha) as dia, COUNT(a) as total " +
           "FROM Asistencia a WHERE a.fecha >= :inicio AND a.fecha <= :fin " +
           "GROUP BY FUNCTION('DATE_TRUNC', 'day', a.fecha) ORDER BY dia")
    List<Object[]> asistenciasPorPeriodo(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    long countByFecha(LocalDate fecha);

    @Query("SELECT COUNT(a) FROM Asistencia a WHERE a.fecha >= :inicio AND a.fecha <= :fin AND a.resultado = 'Permitido'")
    long countPermitidosEnPeriodo(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}
