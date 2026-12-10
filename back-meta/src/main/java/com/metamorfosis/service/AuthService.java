package com.metamorfosis.service;

import com.metamorfosis.dto.request.LoginRequest;
import com.metamorfosis.dto.response.AuthResponse;
import com.metamorfosis.dto.response.UsuarioResponse;
import com.metamorfosis.entity.Usuario;
import com.metamorfosis.exception.UnauthorizedException;
import com.metamorfosis.mapper.UsuarioMapper;
import com.metamorfosis.repository.UsuarioRepository;
import com.metamorfosis.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            Usuario usuario = (Usuario) authentication.getPrincipal();
            usuario.setUltimoAcceso(LocalDateTime.now());
            usuarioRepository.save(usuario);

            String token = jwtTokenProvider.generateToken(usuario);
            UsuarioResponse usuarioResponse = usuarioMapper.toResponse(usuario);

            return AuthResponse.builder()
                    .token(token)
                    .tipo("Bearer")
                    .usuario(usuarioResponse)
                    .build();
        } catch (BadCredentialsException e) {
            throw new UnauthorizedException("Credenciales invalidas");
        }
    }

    public UsuarioResponse getCurrentUser(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Usuario no encontrado"));
        return usuarioMapper.toResponse(usuario);
    }
}
