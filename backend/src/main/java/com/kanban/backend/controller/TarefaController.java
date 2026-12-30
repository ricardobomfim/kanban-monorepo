package com.kanban.backend.controller;

import com.kanban.backend.config.OpenApiConfig;
import com.kanban.backend.dto.TarefaRequest;
import com.kanban.backend.dto.TarefaResponse;
import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.security.UsuarioPrincipal;
import com.kanban.backend.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/tarefas")
@Tag(name = "Tarefas", description = "Endpoints REST para gerenciamento de tarefas Kanban")
@SecurityRequirement(name = OpenApiConfig.BEARER_SCHEME_NAME)
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    @Operation(summary = "Listar tarefas", description = "Retorna todas as tarefas com filtros opcionais por status e prioridade")
    @ApiResponse(responseCode = "200", description = "Lista de tarefas retornada com sucesso")
    public ResponseEntity<List<TarefaResponse>> listar(
            @AuthenticationPrincipal UsuarioPrincipal usuarioLogado,
            @Parameter(description = "Filtrar por status (A_FAZER, FAZENDO, CONCLUIDO)")
            @RequestParam(required = false) StatusTarefa status,
            @Parameter(description = "Filtrar por prioridade (BAIXA, MEDIA, ALTA)")
            @RequestParam(required = false) PrioridadeTarefa prioridade
    ) {
        return ResponseEntity.ok(tarefaService.listar(usuarioLogado.getId(), status, prioridade));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarefa por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarefa encontrada"),
            @ApiResponse(responseCode = "404", description = "Tarefa não encontrada")
    })
    public ResponseEntity<TarefaResponse> buscarPorId(
            @AuthenticationPrincipal UsuarioPrincipal usuarioLogado,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(tarefaService.buscarPorId(usuarioLogado.getId(), id));
    }

    @PostMapping
    @Operation(summary = "Criar nova tarefa")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tarefa criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<TarefaResponse> criar(
            @AuthenticationPrincipal UsuarioPrincipal usuarioLogado,
            @Valid @RequestBody TarefaRequest request
    ) {
        TarefaResponse criada = tarefaService.criar(usuarioLogado.getId(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tarefa existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarefa atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Tarefa não encontrada")
    })
    public ResponseEntity<TarefaResponse> atualizar(
            @AuthenticationPrincipal UsuarioPrincipal usuarioLogado,
            @PathVariable Long id,
            @Valid @RequestBody TarefaRequest request
    ) {
        return ResponseEntity.ok(tarefaService.atualizar(usuarioLogado.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir tarefa por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tarefa excluída com sucesso"),
            @ApiResponse(responseCode = "404", description = "Tarefa não encontrada")
    })
    public ResponseEntity<Void> deletar(
            @AuthenticationPrincipal UsuarioPrincipal usuarioLogado,
            @PathVariable Long id
    ) {
        tarefaService.deletar(usuarioLogado.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
