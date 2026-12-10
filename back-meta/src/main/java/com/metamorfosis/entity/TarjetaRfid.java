package com.metamorfosis.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tarjetas_rfid")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarjetaRfid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String uid;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "socio_id", unique = true)
    private Socio socio;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activa = true;

    @Column(name = "asignada_en")
    private LocalDateTime asignadaEn;

    @Column(name = "creado_en", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();
}
