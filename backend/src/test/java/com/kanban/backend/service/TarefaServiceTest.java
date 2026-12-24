package com.kanban.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kanban.backend.dto.TarefaRequest;
import com.kanban.backend.dto.TarefaResponse;
import com.kanban.backend.exception.TarefaNotFoundException;
import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.model.Tarefa;
import com.kanban.backend.repository.TarefaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    void deveCriarTarefaComValoresPadraoQuandoStatusEPrioridadeForemNulos() {
        TarefaRequest request = new TarefaRequest(
                "  Implementar API Kanban  ",
                "Criar endpoints REST iniciais",
                null,
                null,
                LocalDate.of(2026, 12, 30)
        );

        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(invocation -> {
            Tarefa t = invocation.getArgument(0);
            t.setId(1L);
            t.setDataCriacao(LocalDateTime.of(2026, 12, 22, 10, 0));
            return t;
        });

        TarefaResponse response = tarefaService.criar(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.titulo()).isEqualTo("Implementar API Kanban");
        assertThat(response.status()).isEqualTo(StatusTarefa.A_FAZER);
        assertThat(response.prioridade()).isEqualTo(PrioridadeTarefa.MEDIA);
        assertThat(response.dataVencimento()).isEqualTo(LocalDate.of(2026, 12, 30));
        verify(tarefaRepository).save(any(Tarefa.class));
    }

    @Test
    void deveListarTodasAsTarefasSemFiltros() {
        Tarefa t1 = criarEntidade(1L, "Tarefa 1", StatusTarefa.A_FAZER, PrioridadeTarefa.ALTA);
        Tarefa t2 = criarEntidade(2L, "Tarefa 2", StatusTarefa.FAZENDO, PrioridadeTarefa.BAIXA);

        when(tarefaRepository.findAllByOrderByDataCriacaoDesc()).thenReturn(List.of(t1, t2));

        List<TarefaResponse> resultado = tarefaService.listar(null, null);

        assertThat(resultado).hasSize(2);
        assertThat(resultado).extracting(TarefaResponse::titulo).containsExactly("Tarefa 1", "Tarefa 2");
        verify(tarefaRepository).findAllByOrderByDataCriacaoDesc();
    }

    @Test
    void deveListarTarefasFiltrandoPorStatusEPrioridade() {
        Tarefa t1 = criarEntidade(1L, "Corrigir bug", StatusTarefa.FAZENDO, PrioridadeTarefa.ALTA);

        when(tarefaRepository.findByStatusAndPrioridadeOrderByDataCriacaoDesc(
                StatusTarefa.FAZENDO, PrioridadeTarefa.ALTA
        )).thenReturn(List.of(t1));

        List<TarefaResponse> resultado = tarefaService.listar(StatusTarefa.FAZENDO, PrioridadeTarefa.ALTA);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).status()).isEqualTo(StatusTarefa.FAZENDO);
        assertThat(resultado.get(0).prioridade()).isEqualTo(PrioridadeTarefa.ALTA);
        verify(tarefaRepository).findByStatusAndPrioridadeOrderByDataCriacaoDesc(
                StatusTarefa.FAZENDO, PrioridadeTarefa.ALTA
        );
    }

    @Test
    void deveLancarExcecaoAoBuscarTarefaInexistente() {
        when(tarefaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarefaService.buscarPorId(99L))
                .isInstanceOf(TarefaNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deveAtualizarTarefaExistente() {
        Tarefa existente = criarEntidade(1L, "Antigo", StatusTarefa.A_FAZER, PrioridadeTarefa.BAIXA);
        TarefaRequest request = new TarefaRequest(
                "Atualizado",
                "Nova descrição",
                StatusTarefa.CONCLUIDO,
                PrioridadeTarefa.ALTA,
                LocalDate.of(2027, 1, 15)
        );

        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TarefaResponse atualizada = tarefaService.atualizar(1L, request);

        assertThat(atualizada.titulo()).isEqualTo("Atualizado");
        assertThat(atualizada.status()).isEqualTo(StatusTarefa.CONCLUIDO);
        assertThat(atualizada.prioridade()).isEqualTo(PrioridadeTarefa.ALTA);
        assertThat(atualizada.dataVencimento()).isEqualTo(LocalDate.of(2027, 1, 15));
    }

    @Test
    void deveDeletarTarefaExistente() {
        Tarefa existente = criarEntidade(1L, "Remover", StatusTarefa.A_FAZER, PrioridadeTarefa.MEDIA);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(existente));

        tarefaService.deletar(1L);

        verify(tarefaRepository).delete(existente);
    }

    private Tarefa criarEntidade(Long id, String titulo, StatusTarefa status, PrioridadeTarefa prioridade) {
        Tarefa tarefa = new Tarefa(titulo, "Descrição", status, prioridade, LocalDate.of(2026, 12, 31));
        tarefa.setId(id);
        tarefa.setDataCriacao(LocalDateTime.of(2026, 12, 22, 12, 0));
        return tarefa;
    }
}
