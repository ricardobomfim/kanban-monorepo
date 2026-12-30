package com.kanban.backend.messaging;

import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
public class TarefaEventProducer {

    private static final Logger log = LoggerFactory.getLogger(TarefaEventProducer.class);

    private final KafkaTemplate<String, TarefaCriadaEvent> kafkaTemplate;
    private final String topicoTarefasCriadas;

    public TarefaEventProducer(
            KafkaTemplate<String, TarefaCriadaEvent> kafkaTemplate,
            @Value("${app.kafka.topics.tarefas-criadas:" + KafkaTopicConfig.TOPICO_TAREFAS_CRIADAS + "}")
            String topicoTarefasCriadas
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicoTarefasCriadas = topicoTarefasCriadas;
    }

    public void publicarTarefaCriada(TarefaCriadaEvent event) {
        String key = String.valueOf(event.tarefaId());
        CompletableFuture<SendResult<String, TarefaCriadaEvent>> future =
                kafkaTemplate.send(topicoTarefasCriadas, key, event);

        if (future != null) {
            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error(
                            "Falha ao publicar evento TarefaCriadaEvent | topico={} tarefaId={} usuarioId={}",
                            topicoTarefasCriadas,
                            event.tarefaId(),
                            event.usuarioId(),
                            ex
                    );
                } else {
                    log.info(
                            "Evento TarefaCriadaEvent publicado | topico={} partition={} offset={} tarefaId={} usuarioId={} prioridade={}",
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset(),
                            event.tarefaId(),
                            event.usuarioId(),
                            event.prioridade()
                    );
                }
            });
        }
    }
}
