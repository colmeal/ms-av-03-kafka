package aula.microservicos.financial;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

// Consome a fila chamado-financeiro e persiste o chamado na base local
@Service
public class ChamadoFinanceiroKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(ChamadoFinanceiroKafkaConsumer.class);

    private final ChamadoFinanceiroRepository repo;

    public ChamadoFinanceiroKafkaConsumer(ChamadoFinanceiroRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = "${topic.name.consumer}")
    public void consume(ChamadoMensagem mensagem) {

        log.info("Chamado financeiro recebido - Id: {} | Cliente: {} | Descrição: {}",
                mensagem.id(), mensagem.nomeCliente(), mensagem.descricao());

        // se a mensagem for reentregue pelo kafka, nao sobrescreve os dados ja preenchidos pelo PUT
        if (repo.existsById(mensagem.id())) {
            log.warn("Chamado financeiro {} já registrado - mensagem ignorada", mensagem.id());
            return;
        }

        // somente os tres primeiros atributos sao definidos neste momento
        ChamadoFinanceiro chamado = new ChamadoFinanceiro();
        chamado.id = mensagem.id();
        chamado.nomeCliente = mensagem.nomeCliente();
        chamado.descricao = mensagem.descricao();
        repo.save(chamado);

        // simula o encaminhamento para a equipe financeira
        log.info("Chamado {} encaminhado para a equipe financeira", mensagem.id());
    }
}
