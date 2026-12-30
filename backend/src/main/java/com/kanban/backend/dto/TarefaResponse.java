package com.kanban.backend.dto;

import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.model.Tarefa;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Representação de resposta de uma tarefa")
public record TarefaResponse(
        Long id,
        String titulo,
        String descricao,
        StatusTarefa status,
        PrioridadeTarefa prioridade,
        LocalDateTime dataCriacao,
        LocalDate dataVencimento,
        Long usuarioId
) {
    public static TarefaResponse fromEntity(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getStatus(),
                tarefa.getPrioridade(),
                tarefa.getDataCriacao(),
                tarefa.getDataVencimento(),
                tarefa.getUsuarioId()
        );
    }
}
