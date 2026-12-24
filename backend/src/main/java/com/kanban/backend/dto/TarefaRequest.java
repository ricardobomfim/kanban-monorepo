package com.kanban.backend.dto;

import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Dados de entrada para criação ou atualização de uma tarefa")
public record TarefaRequest(
        @Schema(description = "Título da tarefa", example = "Configurar pipeline CI/CD")
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        String titulo,

        @Schema(description = "Descrição detalhada da tarefa", example = "Adicionar workflow do GitHub Actions para rodar testes Maven")
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String descricao,

        @Schema(description = "Status atual no quadro Kanban (padrão: A_FAZER)", example = "A_FAZER")
        StatusTarefa status,

        @Schema(description = "Prioridade da tarefa (padrão: MEDIA)", example = "ALTA")
        PrioridadeTarefa prioridade,

        @Schema(description = "Data prevista de vencimento (YYYY-MM-DD)", example = "2026-12-31")
        LocalDate dataVencimento
) {
}
