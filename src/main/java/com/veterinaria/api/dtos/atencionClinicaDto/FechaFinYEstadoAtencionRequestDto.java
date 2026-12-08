package com.veterinaria.api.dtos.atencionClinicaDto;

import com.veterinaria.api.entity.enums.EstadoAtencionClinica;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record FechaFinYEstadoAtencionRequestDto(
        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDate fechaFin,

        @NotNull(message = "El estado de la atencion clínica es obligatorio")
        EstadoAtencionClinica estadoAtencionClinica,

        @NotNull(message = "El id de la mascota es obligatorio")
        Long mascotaId
) {
}
