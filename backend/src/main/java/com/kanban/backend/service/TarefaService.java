package com.kanban.backend.service;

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
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;
    private final TarefaEventProducer tarefaEventProducer;

    public TarefaService(
            TarefaRepository tarefaRepository,
            UsuarioRepository usuarioRepository,
            TarefaEventProducer tarefaEventProducer
    ) {
        this.tarefaRepository = tarefaRepository;
        this.usuarioRepository = usuarioRepository;
        this.tarefaEventProducer = tarefaEventProducer;
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listar(Long usuarioId, StatusTarefa status, PrioridadeTarefa prioridade) {
        List<Tarefa> tarefas;

        if (status != null && prioridade != null) {
            tarefas = tarefaRepository.findByUsuarioIdAndStatusAndPrioridadeOrderByDataCriacaoDesc(
                    usuarioId, status, prioridade
            );
        } else if (status != null) {
            tarefas = tarefaRepository.findByUsuarioIdAndStatusOrderByDataCriacaoDesc(usuarioId, status);
        } else if (prioridade != null) {
            tarefas = tarefaRepository.findByUsuarioIdAndPrioridadeOrderByDataCriacaoDesc(usuarioId, prioridade);
        } else {
            tarefas = tarefaRepository.findByUsuarioIdOrderByDataCriacaoDesc(usuarioId);
        }

        return tarefas.stream()
                .map(TarefaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TarefaResponse buscarPorId(Long usuarioId, Long id) {
        Tarefa tarefa = buscarEntidadeDoUsuario(usuarioId, id);
        return TarefaResponse.fromEntity(tarefa);
    }

    @Transactional
    public TarefaResponse criar(Long usuarioId, TarefaRequest request) {
        Usuario dono = usuarioRepository.getReferenceById(usuarioId);
        Tarefa tarefa = new Tarefa(
                request.titulo().trim(),
                request.descricao(),
                request.status() != null ? request.status() : StatusTarefa.A_FAZER,
                request.prioridade() != null ? request.prioridade() : PrioridadeTarefa.MEDIA,
                request.dataVencimento(),
                dono
        );
        Tarefa salva = tarefaRepository.save(tarefa);
        tarefaEventProducer.publicarTarefaCriada(TarefaCriadaEvent.fromEntity(salva));
        return TarefaResponse.fromEntity(salva);
    }

    @Transactional
    public TarefaResponse atualizar(Long usuarioId, Long id, TarefaRequest request) {
        Tarefa existente = buscarEntidadeDoUsuario(usuarioId, id);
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
    public void deletar(Long usuarioId, Long id) {
        Tarefa existente = buscarEntidadeDoUsuario(usuarioId, id);
        tarefaRepository.delete(existente);
    }

    private Tarefa buscarEntidadeDoUsuario(Long usuarioId, Long id) {
        return tarefaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new TarefaNotFoundException(id));
    }
}
