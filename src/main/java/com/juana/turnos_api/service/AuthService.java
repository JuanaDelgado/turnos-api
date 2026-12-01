package com.juana.turnos_api.service;

import com.juana.turnos_api.dto.AuthResponse;
import com.juana.turnos_api.dto.LoginRequest;
import com.juana.turnos_api.dto.RegistroRequest;
import com.juana.turnos_api.dto.UsuarioResponse;
import com.juana.turnos_api.exception.ReglaNegocioException;
import com.juana.turnos_api.model.Rol;
import com.juana.turnos_api.model.Usuario;
import com.juana.turnos_api.repository.UsuarioRepository;
import com.juana.turnos_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private  final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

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

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserDetails usuario = (UserDetails) authentication.getPrincipal();
        return new AuthResponse(jwtService.generarToken(usuario));
    }
}
