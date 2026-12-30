package com.kanban.backend.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class TarefaEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TarefaEventConsumer.class);

    @KafkaListener(
            topics = "${app.kafka.topics.tarefas-criadas:" + KafkaTopicConfig.TOPICO_TAREFAS_CRIADAS + "}",
            groupId = "kanban-notificacao-group"
    )
    public void consumirTarefaCriada(
            TarefaCriadaEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info(
                "Notificacao de tarefa criada consumida | groupId=kanban-notificacao-group topico={} partition={} offset={} tarefaId={} usuarioId={} prioridade={} titulo='{}' dataCriacao={}",
                topic,
                partition,
                offset,
                event.tarefaId(),
                event.usuarioId(),
                event.prioridade(),
                event.titulo(),
                event.dataCriacao()
        );
    }
}
