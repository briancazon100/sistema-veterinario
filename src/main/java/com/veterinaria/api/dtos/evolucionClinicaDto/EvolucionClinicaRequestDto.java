package com.veterinaria.api.dtos.evolucionClinicaDto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record EvolucionClinicaRequestDto(
        @NotNull(message = "La fecha y hora es obligatorio")
        LocalDateTime fechaHora,
        Double peso,
        Double temperatura,
        Integer frecuenciaCardiaca,

        @NotNull(message = "Las notas de la evolucion es obligatoria")
        String notasEvolucion,

        @NotNull(message = "El id de la atenciòn es obligatorio")
        Long atencionId,

        @NotNull(message = "El id del veterinario es obligatorio")
        Long veterinarioId
) {
}
