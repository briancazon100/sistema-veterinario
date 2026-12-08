package com.veterinaria.api.dtos.atencionClinicaDto;

import com.veterinaria.api.entity.enums.EstadoAtencionClinica;
import com.veterinaria.api.entity.enums.TipoAtencion;

public record CambiarEstadoRequestDto(
        TipoAtencion tipoAtencion,
        EstadoAtencionClinica estadoAtencionClinica
) {
}
