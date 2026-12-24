package com.kanban.backend.service;

import com.kanban.backend.dto.TarefaRequest;
import com.kanban.backend.dto.TarefaResponse;
import com.kanban.backend.exception.TarefaNotFoundException;
import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.model.Tarefa;
import com.kanban.backend.repository.TarefaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;

    public TarefaService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listar(StatusTarefa status, PrioridadeTarefa prioridade) {
        List<Tarefa> tarefas;

        if (status != null && prioridade != null) {
            tarefas = tarefaRepository.findByStatusAndPrioridadeOrderByDataCriacaoDesc(status, prioridade);
        } else if (status != null) {
            tarefas = tarefaRepository.findByStatusOrderByDataCriacaoDesc(status);
        } else if (prioridade != null) {
            tarefas = tarefaRepository.findByPrioridadeOrderByDataCriacaoDesc(prioridade);
        } else {
            tarefas = tarefaRepository.findAllByOrderByDataCriacaoDesc();
        }

        return tarefas.stream()
                .map(TarefaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TarefaResponse buscarPorId(Long id) {
        Tarefa tarefa = buscarEntidadeOuLancar(id);
        return TarefaResponse.fromEntity(tarefa);
    }

    @Transactional
    public TarefaResponse criar(TarefaRequest request) {
        Tarefa tarefa = new Tarefa(
                request.titulo().trim(),
                request.descricao(),
                request.status() != null ? request.status() : StatusTarefa.A_FAZER,
                request.prioridade() != null ? request.prioridade() : PrioridadeTarefa.MEDIA,
                request.dataVencimento()
        );
        Tarefa salva = tarefaRepository.save(tarefa);
        return TarefaResponse.fromEntity(salva);
    }

    @Transactional
    public TarefaResponse atualizar(Long id, TarefaRequest request) {
        Tarefa existente = buscarEntidadeOuLancar(id);
        existente.setTitulo(request.titulo().trim());
        existente.setDescricao(request.descricao());
        if (request.status() != null) {
            existente.setStatus(request.status());
        }
        if (request.prioridade() != null) {
            existente.setPrioridade(request.prioridade());
        }
        existente.setDataVencimento(request.dataVencimento());

        Tarefa atualizada = tarefaRepository.save(existente);
        return TarefaResponse.fromEntity(atualizada);
    }

    @Transactional
    public void deletar(Long id) {
        Tarefa existente = buscarEntidadeOuLancar(id);
        tarefaRepository.delete(existente);
    }

    private Tarefa buscarEntidadeOuLancar(Long id) {
        return tarefaRepository.findById(id)
                .orElseThrow(() -> new TarefaNotFoundException(id));
    }
}
