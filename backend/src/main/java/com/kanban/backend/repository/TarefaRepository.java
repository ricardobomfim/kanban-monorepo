package com.kanban.backend.repository;

import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.model.Tarefa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    List<Tarefa> findByUsuarioIdOrderByDataCriacaoDesc(Long usuarioId);

    List<Tarefa> findByUsuarioIdAndStatusOrderByDataCriacaoDesc(Long usuarioId, StatusTarefa status);

    List<Tarefa> findByUsuarioIdAndPrioridadeOrderByDataCriacaoDesc(
            Long usuarioId,
            PrioridadeTarefa prioridade
    );

    List<Tarefa> findByUsuarioIdAndStatusAndPrioridadeOrderByDataCriacaoDesc(
            Long usuarioId,
            StatusTarefa status,
            PrioridadeTarefa prioridade
    );

    Optional<Tarefa> findByIdAndUsuarioId(Long id, Long usuarioId);
}
