package com.juana.turnos_api.dto;

import com.juana.turnos_api.model.Rol;

public record UsuarioResponse(Long id, String email, Rol rol) {
}
