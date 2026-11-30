package aula.microservicos.ticket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

// Responsavel pela TRIAGEM: identifica a fila de acordo com a categoria e publica a mensagem
@Service
public class ChamadoKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(ChamadoKafkaProducer.class);

    @Value("${topic.chamado.tecnico}")
    private String topicoTecnico;

    @Value("${topic.chamado.financeiro}")
    private String topicoFinanceiro;

    private final KafkaTemplate<String, ChamadoMensagem> kafkaTemplate;
    private final HistoricoChamadoRepository historicoRepo;

    public ChamadoKafkaProducer(KafkaTemplate<String, ChamadoMensagem> kafkaTemplate,
            HistoricoChamadoRepository historicoRepo) {
        this.kafkaTemplate = kafkaTemplate;
        this.historicoRepo = historicoRepo;
    }

    // TECNICO -> chamado-tecnico | FINANCEIRO -> chamado-financeiro
    public String triagem(Categoria categoria) {
        return switch (categoria) {
            case TECNICO -> topicoTecnico;
            case FINANCEIRO -> topicoFinanceiro;
        };
    }

    public void encaminhar(Chamado chamado) {

        String topico = triagem(chamado.categoria);
        ChamadoMensagem mensagem = new ChamadoMensagem(chamado.id, chamado.nomeCliente, chamado.descricao);

        try {
            // a chave da mensagem e o id do chamado
            kafkaTemplate.send(topico, String.valueOf(chamado.id), mensagem)
                    .whenComplete((result, exception) -> {

                        if (exception != null) {
                            falhaEnvio(chamado, topico, exception);
                        } else {
                            log.info("Mensagem enviada: {}", mensagem);
                            log.info("Tópico: {} | Partição: {}",
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition());
                            historicoRepo.save(new HistoricoChamado(chamado.id,
                                    "Chamado encaminhado para a fila " + topico));
                        }
                    });
        } catch (Exception exception) {
            // ex.: kafka fora do ar (o chamado ja esta salvo, somente registra a falha)
            falhaEnvio(chamado, topico, exception);
        }
    }

    private void falhaEnvio(Chamado chamado, String topico, Throwable exception) {
        log.error("Erro ao enviar chamado {} para a fila {}", chamado.id, topico, exception);
        historicoRepo.save(new HistoricoChamado(chamado.id,
                "Falha ao encaminhar para a fila " + topico));
    }
}
