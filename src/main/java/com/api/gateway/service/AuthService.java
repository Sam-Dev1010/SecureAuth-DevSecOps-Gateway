package com.api.gateway.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.api.gateway.dto.AuthResponse;
import com.api.gateway.dto.LoginRequest;
import com.api.gateway.dto.ResgisterRequest;
import com.api.gateway.model.User;
import com.api.gateway.repository.UserRepository;
import com.api.gateway.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // 1. REGISTRAR UN NUEVO USUARIO
    public AuthResponse register(ResgisterRequest request) {
        // Encriptamos la contraseña usando BCrypt antes de guardarla
        User user = new User(
                null,
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getRoles()
        );
        
        userRepository.save(user);
        
        // Generamos un token JWT de bienvenida de inmediato
        String token = jwtService.generateToken(user.getUsername(), user.getRoles());
        return new AuthResponse(token);
    }

    // 2. INICIAR SESIÓN (AUTENTICAR)
    public AuthResponse login(LoginRequest request) {
        // El AuthenticationManager se encarga de validar si el usuario existe y la contraseña coincide
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // Si la autenticación no lanzó excepción, buscamos al usuario para sacar sus roles
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // Retornamos el token JWT válido para que el cliente lo use en sus cabeceras
        String token = jwtService.generateToken(user.getUsername(), user.getRoles());
        return new AuthResponse(token);
    }
}
