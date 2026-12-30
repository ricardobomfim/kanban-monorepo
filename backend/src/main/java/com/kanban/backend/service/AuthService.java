package com.kanban.backend.service;

import com.kanban.backend.dto.AuthResponse;
import com.kanban.backend.dto.LoginRequest;
import com.kanban.backend.dto.RegisterRequest;
import com.kanban.backend.dto.UsuarioResumoResponse;
import com.kanban.backend.exception.EmailJaCadastradoException;
import com.kanban.backend.model.Usuario;
import com.kanban.backend.repository.UsuarioRepository;
import com.kanban.backend.security.JwtService;
import com.kanban.backend.security.UsuarioPrincipal;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new EmailJaCadastradoException(emailNormalizado);
        }

        Usuario novoUsuario = new Usuario(
                request.nome().trim(),
                emailNormalizado,
                passwordEncoder.encode(request.senha())
        );

        Usuario salvo = usuarioRepository.save(novoUsuario);
        String token = jwtService.gerarToken(salvo.getId(), salvo.getEmail());

        return AuthResponse.bearer(
                token,
                jwtService.getExpirationMs(),
                UsuarioResumoResponse.fromEntity(salvo)
        );
    }

    public AuthResponse autenticar(LoginRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase(Locale.ROOT);
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(emailNormalizado, request.senha())
        );

        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();
        String token = jwtService.gerarToken(principal.getId(), principal.getEmail());

        return AuthResponse.bearer(
                token,
                jwtService.getExpirationMs(),
                new UsuarioResumoResponse(principal.getId(), principal.getNome(), principal.getEmail())
        );
    }
}
