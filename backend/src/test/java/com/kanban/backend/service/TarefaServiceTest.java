package com.kanban.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kanban.backend.dto.TarefaRequest;
import com.kanban.backend.dto.TarefaResponse;
import com.kanban.backend.exception.TarefaNotFoundException;
import com.kanban.backend.messaging.TarefaCriadaEvent;
import com.kanban.backend.messaging.TarefaEventProducer;
import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.model.Tarefa;
import com.kanban.backend.model.Usuario;
import com.kanban.backend.repository.TarefaRepository;
import com.kanban.backend.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    private static final Long USUARIO_ID = 10L;

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TarefaEventProducer tarefaEventProducer;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    void deveCriarTarefaVinculadaAoUsuarioComValoresPadrao() {
        Usuario dono = criarUsuario(USUARIO_ID);
        TarefaRequest request = new TarefaRequest(
                "  Implementar autenticação JWT  ",
                "Adicionar Spring Security stateless",
                null,
                null,
                LocalDate.of(2026, 12, 30)
        );

        when(usuarioRepository.getReferenceById(USUARIO_ID)).thenReturn(dono);
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(invocation -> {
            Tarefa t = invocation.getArgument(0);
            t.setId(1L);
            t.setDataCriacao(LocalDateTime.of(2026, 12, 23, 10, 0));
            return t;
        });

        TarefaResponse response = tarefaService.criar(USUARIO_ID, request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.titulo()).isEqualTo("Implementar autenticação JWT");
        assertThat(response.status()).isEqualTo(StatusTarefa.A_FAZER);
        assertThat(response.prioridade()).isEqualTo(PrioridadeTarefa.MEDIA);
        assertThat(response.usuarioId()).isEqualTo(USUARIO_ID);
        verify(tarefaRepository).save(any(Tarefa.class));

        ArgumentCaptor<TarefaCriadaEvent> eventCaptor = ArgumentCaptor.forClass(TarefaCriadaEvent.class);
        verify(tarefaEventProducer).publicarTarefaCriada(eventCaptor.capture());
        TarefaCriadaEvent eventoPublicado = eventCaptor.getValue();
        assertThat(eventoPublicado.tarefaId()).isEqualTo(1L);
        assertThat(eventoPublicado.titulo()).isEqualTo("Implementar autenticação JWT");
        assertThat(eventoPublicado.prioridade()).isEqualTo(PrioridadeTarefa.MEDIA);
        assertThat(eventoPublicado.usuarioId()).isEqualTo(USUARIO_ID);
        assertThat(eventoPublicado.dataCriacao()).isEqualTo(LocalDateTime.of(2026, 12, 23, 10, 0));
    }

    @Test
    void deveListarApenasTarefasDoUsuarioAutenticado() {
        Usuario dono = criarUsuario(USUARIO_ID);
        Tarefa t1 = criarEntidade(1L, "Tarefa 1", StatusTarefa.A_FAZER, PrioridadeTarefa.ALTA, dono);
        Tarefa t2 = criarEntidade(2L, "Tarefa 2", StatusTarefa.FAZENDO, PrioridadeTarefa.BAIXA, dono);

        when(tarefaRepository.findByUsuarioIdOrderByDataCriacaoDesc(USUARIO_ID)).thenReturn(List.of(t1, t2));

        List<TarefaResponse> resultado = tarefaService.listar(USUARIO_ID, null, null);

        assertThat(resultado).hasSize(2);
        assertThat(resultado).allMatch(t -> USUARIO_ID.equals(t.usuarioId()));
        verify(tarefaRepository).findByUsuarioIdOrderByDataCriacaoDesc(USUARIO_ID);
    }

    @Test
    void deveListarTarefasFiltrandoPorUsuarioStatusEPrioridade() {
        Usuario dono = criarUsuario(USUARIO_ID);
        Tarefa t1 = criarEntidade(1L, "Corrigir filtro", StatusTarefa.FAZENDO, PrioridadeTarefa.ALTA, dono);

        when(tarefaRepository.findByUsuarioIdAndStatusAndPrioridadeOrderByDataCriacaoDesc(
                USUARIO_ID, StatusTarefa.FAZENDO, PrioridadeTarefa.ALTA
        )).thenReturn(List.of(t1));

        List<TarefaResponse> resultado = tarefaService.listar(USUARIO_ID, StatusTarefa.FAZENDO, PrioridadeTarefa.ALTA);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).status()).isEqualTo(StatusTarefa.FAZENDO);
        assertThat(resultado.get(0).prioridade()).isEqualTo(PrioridadeTarefa.ALTA);
    }

    @Test
    void deveBloquearAcessoATarefaDeOutroUsuario() {
        Long outroUsuarioId = 20L;
        when(tarefaRepository.findByIdAndUsuarioId(1L, outroUsuarioId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarefaService.buscarPorId(outroUsuarioId, 1L))
                .isInstanceOf(TarefaNotFoundException.class)
                .hasMessageContaining("1");
    }

    @Test
    void deveAtualizarTarefaDoProprioUsuario() {
        Usuario dono = criarUsuario(USUARIO_ID);
        Tarefa existente = criarEntidade(1L, "Antigo", StatusTarefa.A_FAZER, PrioridadeTarefa.BAIXA, dono);
        TarefaRequest request = new TarefaRequest(
                "Atualizado",
                "Nova descrição",
                StatusTarefa.CONCLUIDO,
                PrioridadeTarefa.ALTA,
                LocalDate.of(2027, 1, 15)
        );

        when(tarefaRepository.findByIdAndUsuarioId(1L, USUARIO_ID)).thenReturn(Optional.of(existente));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TarefaResponse atualizada = tarefaService.atualizar(USUARIO_ID, 1L, request);

        assertThat(atualizada.titulo()).isEqualTo("Atualizado");
        assertThat(atualizada.status()).isEqualTo(StatusTarefa.CONCLUIDO);
        assertThat(atualizada.prioridade()).isEqualTo(PrioridadeTarefa.ALTA);
        assertThat(atualizada.usuarioId()).isEqualTo(USUARIO_ID);
    }

    @Test
    void deveDeletarTarefaDoProprioUsuario() {
        Usuario dono = criarUsuario(USUARIO_ID);
        Tarefa existente = criarEntidade(1L, "Remover", StatusTarefa.A_FAZER, PrioridadeTarefa.MEDIA, dono);
        when(tarefaRepository.findByIdAndUsuarioId(1L, USUARIO_ID)).thenReturn(Optional.of(existente));

        tarefaService.deletar(USUARIO_ID, 1L);

        verify(tarefaRepository).delete(existente);
    }

    private Usuario criarUsuario(Long id) {
        Usuario usuario = new Usuario("Ricardo", "ricardo@kanban.dev", "hash-bcrypt");
        usuario.setId(id);
        return usuario;
    }

    private Tarefa criarEntidade(
            Long id,
            String titulo,
            StatusTarefa status,
            PrioridadeTarefa prioridade,
            Usuario dono
    ) {
        Tarefa tarefa = new Tarefa(titulo, "Descrição", status, prioridade, LocalDate.of(2026, 12, 31), dono);
        tarefa.setId(id);
        tarefa.setDataCriacao(LocalDateTime.of(2026, 12, 23, 12, 0));
        return tarefa;
    }
}
