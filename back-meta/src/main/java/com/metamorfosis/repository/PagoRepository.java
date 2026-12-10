package com.metamorfosis.repository;

import com.metamorfosis.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Integer> {

    List<Pago> findBySocioId(Integer socioId);

    List<Pago> findByFechaPagoBetween(LocalDate inicio, LocalDate fin);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = 'Completado' AND p.fechaPago = :fecha")
    BigDecimal ingresosDelDia(@Param("fecha") LocalDate fecha);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = 'Completado' AND " +
           "p.fechaPago BETWEEN :inicio AND :fin")
    BigDecimal ingresosDelPeriodo(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("SELECT FUNCTION('DATE_TRUNC', 'month', p.fechaPago) as mes, COALESCE(SUM(p.monto), 0) as total " +
           "FROM Pago p WHERE p.estado = 'Completado' GROUP BY FUNCTION('DATE_TRUNC', 'month', p.fechaPago) " +
           "ORDER BY mes DESC")
    List<Object[]> ingresosMensuales();
}
