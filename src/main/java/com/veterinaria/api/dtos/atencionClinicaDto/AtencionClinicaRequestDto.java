package com.veterinaria.api.dtos.atencionClinicaDto;

import com.veterinaria.api.entity.enums.EstadoAtencionClinica;
import com.veterinaria.api.entity.enums.TipoAtencion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AtencionClinicaRequestDto(

        @NotBlank(message = "El motivo es obligatorio")
        String motivo,


        Double peso,


        Double temperatura,

        Integer frecuenciaCardiaca,

        String diagnostico,

        String observaciones,


        @NotNull(message = "La mascota es obligatoria")
        Long mascotaId,

        @NotNull(message = "El veterinario es obligatorio")
        Long veterinarioId,

        LocalDate fechaFin,

        String detalleProcedimiento,

        @NotNull(message = "El tipo de atenciòn es obligatorio")
        TipoAtencion tipoAtencion,

        @NotNull(message = "El estado es obligatorio")
        EstadoAtencionClinica estado




) {
}
