package com.metamorfosis.repository;

import com.metamorfosis.entity.Membresia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MembresiaRepository extends JpaRepository<Membresia, Integer> {
    List<Membresia> findByEstado(String estado);
    boolean existsByNombre(String nombre);
}
