package aula.microservicos.ticket;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Cria os topicos (filas) no kafka caso ainda nao existam
@Configuration
public class KafkaConfig {

    @Value("${topic.chamado.tecnico}")
    private String topicoTecnico;

    @Value("${topic.chamado.financeiro}")
    private String topicoFinanceiro;

    @Bean
    public NewTopic topicoTecnico() {
        return TopicBuilder.name(topicoTecnico)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topicoFinanceiro() {
        return TopicBuilder.name(topicoFinanceiro)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
