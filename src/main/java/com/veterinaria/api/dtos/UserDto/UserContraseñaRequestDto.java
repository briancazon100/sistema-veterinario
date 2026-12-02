package com.veterinaria.api.dtos.UserDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserContraseñaRequestDto(
        @NotBlank(message = "La contraseña  actual es obligatoria")
        String contraseñaActual,

        @NotBlank(message = "La nueva contraseña es obligatoria")
        String contraseñaNueva
) {
}
