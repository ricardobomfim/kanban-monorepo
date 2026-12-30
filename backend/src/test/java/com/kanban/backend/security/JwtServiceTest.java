package com.kanban.backend.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "a2FuYmFuLXNlY3JldC1rZXktdGVzdC1vbmx5LTI1Ni1iaXRzLW1pbmltdW0tbGVuZ3Ro";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, 3600000L);
    }

    @Test
    void deveGerarEValidarTokenComEmailEUsuarioId() {
        UsuarioPrincipal principal = new UsuarioPrincipal(7L, "Maria", "maria@kanban.dev", "hash");

        String token = jwtService.gerarToken(principal.getId(), principal.getEmail());

        assertThat(token).isNotBlank();
        assertThat(jwtService.extrairEmail(token)).isEqualTo("maria@kanban.dev");
        assertThat(jwtService.extrairUsuarioId(token)).isEqualTo(7L);
        assertThat(jwtService.isTokenValido(token, principal)).isTrue();
    }

    @Test
    void deveRejeitarTokenParaUsuarioDiferente() {
        String token = jwtService.gerarToken(7L, "maria@kanban.dev");
        UsuarioPrincipal outro = new UsuarioPrincipal(8L, "Joao", "joao@kanban.dev", "hash");

        assertThat(jwtService.isTokenValido(token, outro)).isFalse();
    }

    @Test
    void deveLancarJwtExceptionParaTokenAdulterado() {
        String token = jwtService.gerarToken(7L, "maria@kanban.dev") + "adulterado";

        assertThatThrownBy(() -> jwtService.extrairEmail(token))
                .isInstanceOf(JwtException.class);
    }
}
