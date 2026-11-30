package aula.microservicos.ticket;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Registra cada evento ocorrido com o chamado (abertura, encaminhamento para a fila, etc...)
@Entity
@Table(name = "TAB_HISTORICO_CHAMADO")
public class HistoricoChamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HISTORICO")
    public Integer id;

    public Integer chamadoId;

    public LocalDateTime dataHora;

    public String evento;

    public HistoricoChamado() {
    }

    public HistoricoChamado(Integer chamadoId, String evento) {
        this.chamadoId = chamadoId;
        this.evento = evento;
        this.dataHora = LocalDateTime.now();
    }
}
