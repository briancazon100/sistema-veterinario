package com.veterinaria.api.entity;

import com.veterinaria.api.entity.enums.EstadoAtencionClinica;
import com.veterinaria.api.entity.enums.TipoAtencion;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "atenciones_clinicas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AtencionClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name="fecha_inicio")
    private LocalDate fechaInicio;


    @Column(nullable = false, name="motivo")
    private String motivo;

    @Column( name="peso_kg")
    private Double  peso;

    @Column( name="temperatura")
    private Double temperatura;

    @Column(name="frecuencia_cardiaca")
    private Integer frecuencia_cardiaca;

    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="mascota_id", nullable = false)
    private Mascota mascota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="veterinario_id", nullable = false)
    private Veterinario veterinario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veterinaria_id", nullable = false)
    private Veterinaria veterinaria;

    @Column(name = "fecha_fin", nullable = true)
    private LocalDate fechaFin;

    @Column(name = "detalle_procedimiento",columnDefinition = "TEXT",nullable = true)
    private String detalleProcedimiento ;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_atencion", nullable = false)
    private TipoAtencion tipoAtencion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoAtencionClinica estado;




}
