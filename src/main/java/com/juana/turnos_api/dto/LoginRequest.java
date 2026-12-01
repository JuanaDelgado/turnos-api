package com.juana.turnos_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El emial no tiene un formato válido")
        String email,

        @NotBlank(message = "La constraseña es obligatoria")
        String password
) {
}
