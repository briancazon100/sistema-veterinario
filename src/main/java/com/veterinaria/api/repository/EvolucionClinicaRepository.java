package com.veterinaria.api.repository;

import com.veterinaria.api.entity.EvolucionClinica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvolucionClinicaRepository extends JpaRepository<EvolucionClinica, Long> {

    //listar todas las evoluciones clinicas de una atencion clinica
    List<EvolucionClinica> findByAtencionClinicaIdAndVeterinariaIdOrderByFechaHoraDesc(Long atencionId, Long veterinariaId);

    Optional<EvolucionClinica> findByIdAndVeterinariaId(Long evolucionId, Long veterinariaId);
}
