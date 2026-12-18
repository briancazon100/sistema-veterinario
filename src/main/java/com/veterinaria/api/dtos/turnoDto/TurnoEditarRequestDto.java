package com.veterinaria.api.dtos.turnoDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record TurnoEditarRequestDto(
        @NotNull(message = "La fecha y hora es obligatoria")
        LocalDateTime fechaHora,

        @NotBlank(message = "El motivo es obligatorio")
        String motivo,

        @NotNull(message = "El id de la mascota es obligatorio")
        Long mascotaId,

        @NotNull(message = "El id del veterinario es obligatorio")
        Long veterinarioId
) {
}
