package com.veterinaria.api.dtos.auditoriaDto;

import java.time.LocalDateTime;

public record AuditoriaResponseDto(
        Long id,
        Long usuario_id,
        String accion,
        String entidad,
        String descripcion,
        LocalDateTime fechaHora
) {
}
