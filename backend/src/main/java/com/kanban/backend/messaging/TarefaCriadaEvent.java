package com.kanban.backend.messaging;

import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.Tarefa;
import java.time.LocalDateTime;

public record TarefaCriadaEvent(
        Long tarefaId,
        String titulo,
        PrioridadeTarefa prioridade,
        Long usuarioId,
        LocalDateTime dataCriacao
) {
    public static TarefaCriadaEvent fromEntity(Tarefa tarefa) {
        return new TarefaCriadaEvent(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getPrioridade(),
                tarefa.getUsuarioId(),
                tarefa.getDataCriacao()
        );
    }
}
