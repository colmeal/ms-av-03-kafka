package aula.microservicos.technical;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

// Consome a fila chamado-tecnico e persiste o chamado na base local
@Service
public class ChamadoTecnicoKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(ChamadoTecnicoKafkaConsumer.class);

    private final ChamadoTecnicoRepository repo;

    public ChamadoTecnicoKafkaConsumer(ChamadoTecnicoRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = "${topic.name.consumer}")
    public void consume(ChamadoMensagem mensagem) {

        log.info("Chamado técnico recebido - Id: {} | Cliente: {} | Descrição: {}",
                mensagem.id(), mensagem.nomeCliente(), mensagem.descricao());

        // se a mensagem for reentregue pelo kafka, nao sobrescreve os dados ja preenchidos pelo PUT
        if (repo.existsById(mensagem.id())) {
            log.warn("Chamado técnico {} já registrado - mensagem ignorada", mensagem.id());
            return;
        }

        // somente os tres primeiros atributos sao definidos neste momento
        ChamadoTecnico chamado = new ChamadoTecnico();
        chamado.id = mensagem.id();
        chamado.nomeCliente = mensagem.nomeCliente();
        chamado.descricao = mensagem.descricao();
        repo.save(chamado);

        // simula o encaminhamento para a equipe tecnica
        log.info("Chamado {} encaminhado para a equipe técnica", mensagem.id());
    }
}
