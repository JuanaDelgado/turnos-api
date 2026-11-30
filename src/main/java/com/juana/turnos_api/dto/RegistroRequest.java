package com.juana.turnos_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El emial no tiene un formato válido")
        String email,

        @NotBlank(message = "La constraseña es obligsatoria")
        @Size(min = 8, message = "La contraseña tiene que tener al menos 8 caracteres")
        String password
) {
}
