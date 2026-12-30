package com.kanban.backend.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String TOPICO_TAREFAS_CRIADAS = "tarefas.criadas";

    @Bean
    public NewTopic tarefasCriadasTopic(
            @Value("${app.kafka.topics.tarefas-criadas:" + TOPICO_TAREFAS_CRIADAS + "}") String topicName
    ) {
        return TopicBuilder.name(topicName)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
