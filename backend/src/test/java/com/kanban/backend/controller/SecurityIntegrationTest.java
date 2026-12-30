package com.kanban.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kanban.backend.config.SecurityConfig;
import com.kanban.backend.dto.AuthResponse;
import com.kanban.backend.dto.TarefaRequest;
import com.kanban.backend.dto.TarefaResponse;
import com.kanban.backend.dto.UsuarioResumoResponse;
import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.security.JwtAuthenticationFilter;
import com.kanban.backend.security.JwtService;
import com.kanban.backend.security.RestAuthenticationEntryPoint;
import com.kanban.backend.security.UsuarioPrincipal;
import com.kanban.backend.service.AuthService;
import com.kanban.backend.service.TarefaService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {TarefaController.class, AuthController.class})
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtService.class,
        RestAuthenticationEntryPoint.class
})
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TarefaService tarefaService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void deveRetornar401AoAcessarTarefasSemToken() throws Exception {
        mockMvc.perform(get("/api/tarefas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/api/tarefas"));
    }

    @Test
    void deveRetornar401ComTokenInvalido() throws Exception {
        mockMvc.perform(get("/api/tarefas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido.aqui"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void devePermitirRegistroELoginSemToken() throws Exception {
        AuthResponse authResponse = AuthResponse.bearer(
                "jwt-fake",
                86400000L,
                new UsuarioResumoResponse(1L, "Ana", "ana@kanban.dev")
        );
        when(authService.registrar(any())).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana",
                                  "email": "ana@kanban.dev",
                                  "senha": "Password123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-fake"))
                .andExpect(jsonPath("$.usuario.email").value("ana@kanban.dev"));
    }

    @Test
    void devePermitirListarECriarTarefasComBearerTokenValido() throws Exception {
        UsuarioPrincipal principal = new UsuarioPrincipal(1L, "Ana", "ana@kanban.dev", "$2a$10$hash");
        String token = jwtService.gerarToken(principal.getId(), principal.getEmail());

        TarefaResponse tarefa = new TarefaResponse(
                10L,
                "Validar JWT",
                "Testar rota protegida",
                StatusTarefa.A_FAZER,
                PrioridadeTarefa.ALTA,
                LocalDateTime.of(2026, 12, 23, 22, 0),
                LocalDate.of(2026, 12, 31),
                1L
        );

        when(userDetailsService.loadUserByUsername("ana@kanban.dev")).thenReturn(principal);
        when(tarefaService.listar(1L, null, null)).thenReturn(List.of(tarefa));
        when(tarefaService.criar(eq(1L), any(TarefaRequest.class))).thenReturn(tarefa);

        mockMvc.perform(get("/api/tarefas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].usuarioId").value(1));

        mockMvc.perform(post("/api/tarefas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Validar JWT",
                                  "descricao": "Testar rota protegida",
                                  "prioridade": "ALTA"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.usuarioId").value(1));
    }
}
