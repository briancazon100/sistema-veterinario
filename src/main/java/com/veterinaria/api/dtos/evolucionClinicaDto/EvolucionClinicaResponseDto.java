package com.veterinaria.api.dtos.evolucionClinicaDto;

import java.time.LocalDateTime;

public record EvolucionClinicaResponseDto(
        Long id,
        LocalDateTime fechaHora,
        Double peso,
        Double temperatura,
        Integer frecuenciaCardiaca,

        String notasEvolucion,
        Long atencionId,
        Long veterinarioId
) {
}
