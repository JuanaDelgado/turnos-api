package com.juana.turnos_api.controller;

import com.juana.turnos_api.dto.AuthResponse;
import com.juana.turnos_api.dto.LoginRequest;
import com.juana.turnos_api.dto.RegistroRequest;
import com.juana.turnos_api.dto.UsuarioResponse;
import com.juana.turnos_api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticación", description = "Registro y login. El login devuelve el token JWT.")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Registrarse", description = "Crea un usuario con rol CLIENTE. La contraseña tiene que tener al menos 8 caracteres.")
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @Operation(summary = "Iniciar sesión", description = "Devuelve un token JWT válido por una hora. Usalo en el botón Authorize.")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return  authService.login(request);
    }
}
