package com.veterinaria.api.dtos.evolucionClinicaDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record EditarEvolucionRequestDto(
        @NotNull(message = "La fecha y hora es obligatorio")
        LocalDateTime fechaHora,
        Double peso,
        Double temperatura,
        Integer frecuenciaCardiaca,

        @NotBlank(message = "Las notas de la evolucion es obligatoria")
        String notasEvolucion

        ) {
}
