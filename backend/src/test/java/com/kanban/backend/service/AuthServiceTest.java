package com.kanban.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kanban.backend.dto.AuthResponse;
import com.kanban.backend.dto.LoginRequest;
import com.kanban.backend.dto.RegisterRequest;
import com.kanban.backend.exception.EmailJaCadastradoException;
import com.kanban.backend.model.Usuario;
import com.kanban.backend.repository.UsuarioRepository;
import com.kanban.backend.security.JwtService;
import com.kanban.backend.security.UsuarioPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void deveRegistrarUsuarioComSenhaCriptografadaERetornarJwt() {
        RegisterRequest request = new RegisterRequest("Ricardo Silva", "Ricardo@Kanban.dev", "Senha@123");

        when(usuarioRepository.existsByEmail("ricardo@kanban.dev")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("$2a$10$hashFake");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario u = invocation.getArgument(0);
            u.setId(5L);
            return u;
        });
        when(jwtService.gerarToken(5L, "ricardo@kanban.dev")).thenReturn("jwt-token-valido");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse response = authService.registrar(request);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        assertThat(captor.getValue().getSenha()).isEqualTo("$2a$10$hashFake");
        assertThat(captor.getValue().getEmail()).isEqualTo("ricardo@kanban.dev");
        assertThat(response.token()).isEqualTo("jwt-token-valido");
        assertThat(response.tipo()).isEqualTo("Bearer");
        assertThat(response.usuario().id()).isEqualTo(5L);
        assertThat(response.usuario().email()).isEqualTo("ricardo@kanban.dev");
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaEstiverCadastrado() {
        RegisterRequest request = new RegisterRequest("Outro", "ricardo@kanban.dev", "Senha@123");
        when(usuarioRepository.existsByEmail("ricardo@kanban.dev")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(request))
                .isInstanceOf(EmailJaCadastradoException.class)
                .hasMessageContaining("ricardo@kanban.dev");
    }

    @Test
    void deveAutenticarUsuarioERetornarJwt() {
        LoginRequest request = new LoginRequest("RICARDO@kanban.dev", "Senha@123");
        UsuarioPrincipal principal = new UsuarioPrincipal(5L, "Ricardo Silva", "ricardo@kanban.dev", "$2a$10$hash");
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(jwtService.gerarToken(5L, "ricardo@kanban.dev")).thenReturn("jwt-login-ok");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse response = authService.autenticar(request);

        assertThat(response.token()).isEqualTo("jwt-login-ok");
        assertThat(response.usuario().nome()).isEqualTo("Ricardo Silva");
    }
}
