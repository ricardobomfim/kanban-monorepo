package com.kanban.backend.messaging;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kanban.backend.model.PrioridadeTarefa;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

@ExtendWith(MockitoExtension.class)
class TarefaEventProducerTest {

    @Mock
    private KafkaTemplate<String, TarefaCriadaEvent> kafkaTemplate;

    private TarefaEventProducer producer;

    @BeforeEach
    void setUp() {
        producer = new TarefaEventProducer(kafkaTemplate, KafkaTopicConfig.TOPICO_TAREFAS_CRIADAS);
    }

    @Test
    void devePublicarEventoNoTopicoTarefasCriadasComChaveTarefaId() {
        TarefaCriadaEvent event = new TarefaCriadaEvent(
                42L,
                "Publicar evento Kafka",
                PrioridadeTarefa.ALTA,
                7L,
                LocalDateTime.of(2026, 12, 28, 22, 30)
        );

        CompletableFuture<SendResult<String, TarefaCriadaEvent>> future = new CompletableFuture<>();
        when(kafkaTemplate.send("tarefas.criadas", "42", event)).thenReturn(future);

        producer.publicarTarefaCriada(event);

        verify(kafkaTemplate).send("tarefas.criadas", "42", event);
    }
}
