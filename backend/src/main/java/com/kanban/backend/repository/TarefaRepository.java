package com.kanban.backend.repository;

import com.kanban.backend.model.PrioridadeTarefa;
import com.kanban.backend.model.StatusTarefa;
import com.kanban.backend.model.Tarefa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    List<Tarefa> findAllByOrderByDataCriacaoDesc();

    List<Tarefa> findByStatusOrderByDataCriacaoDesc(StatusTarefa status);

    List<Tarefa> findByPrioridadeOrderByDataCriacaoDesc(PrioridadeTarefa prioridade);

    List<Tarefa> findByStatusAndPrioridadeOrderByDataCriacaoDesc(
            StatusTarefa status,
            PrioridadeTarefa prioridade
    );
}
