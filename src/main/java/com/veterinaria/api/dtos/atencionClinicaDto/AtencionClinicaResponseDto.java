package com.veterinaria.api.dtos.atencionClinicaDto;

import com.veterinaria.api.entity.enums.EstadoAtencionClinica;
import com.veterinaria.api.entity.enums.TipoAtencion;

import java.time.LocalDate;

public record AtencionClinicaResponseDto(
        Long id,
        LocalDate fecha,
        String motivo,
        Double peso,
        Double temperatura,
        Integer frecuenciaCardiaca,
        String diagnostico,
        String observaciones,
        Long mascotaId,
        String nombreMascota,
        Long veterinarioId,
        String nombreVeterinario,
        LocalDate fechaFin,
        String detalleProcedimiento,
        TipoAtencion tipoAtencion,
        EstadoAtencionClinica estado
) {
}
