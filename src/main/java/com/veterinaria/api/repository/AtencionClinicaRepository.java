package com.veterinaria.api.repository;

import com.veterinaria.api.entity.AtencionClinica;
import com.veterinaria.api.entity.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AtencionClinicaRepository extends JpaRepository<AtencionClinica, Long>, JpaSpecificationExecutor<AtencionClinica> {

    Optional<AtencionClinica> findByIdAndVeterinariaId(Long id, Long veterinariaId);
    // Obtener historial clínico de una mascota ordenado por fecha descendente
    List<AtencionClinica> findByMascotaIdAndVeterinariaIdOrderByFechaInicioDesc(Long mascotaId, Long veterinariaId);



    //obtener todas las consultas del mes actual
    List<AtencionClinica> findByVeterinariaIdAndFechaInicioBetween(Long veterinariaId, LocalDate inicio, LocalDate fin);

    boolean existsByIdAndVeterinariaId(Long id, Long veterinariaId);



}
