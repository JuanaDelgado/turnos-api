package com.juana.turnos_api.service;

import com.juana.turnos_api.dto.RegistroRequest;
import com.juana.turnos_api.dto.UsuarioResponse;
import com.juana.turnos_api.exception.ReglaNegocioException;
import com.juana.turnos_api.model.Rol;
import com.juana.turnos_api.model.Usuario;
import com.juana.turnos_api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private  final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ReglaNegocioException("Ya existe un usuario con el email " +request.email());
        }
        String passwordEncriptada = passwordEncoder.encode(request.password());
        Usuario usuario = new Usuario(null, request.email(), passwordEncriptada, Rol.CLIENTE);
        Usuario guardado = usuarioRepository.save(usuario);
        return new UsuarioResponse(guardado.getId(), guardado.getEmail(), guardado.getRol());
    }
}
