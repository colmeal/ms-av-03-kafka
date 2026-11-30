package aula.microservicos.technical;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(name = "ChamadoTecnico", description = "Chamado técnico recebido da fila chamado-tecnico")
@Entity
@Table(name = "TAB_CHAMADO_TECNICO")
public class ChamadoTecnico {

    // id, nomeCliente e descricao: valores vindos da mensagem da fila
    // (o id e o mesmo do chamado no ticket-service, por isso nao e gerado aqui)
    @Id
    @Column(name = "ID_CHAMADO")
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    public Integer id;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    public String nomeCliente;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    @Column(length = 1000)
    public String descricao;

    // demais atributos: preenchidos posteriormente pelo PUT
    @Schema(description = "FIBRA, RADIO ou CABO", example = "FIBRA")
    @Enumerated(EnumType.STRING)
    public TipoConexao tipoConexao;

    @Schema(description = "Velocidade contratada em Mbps", example = "500")
    @PositiveOrZero(message = "Velocidade contratada não pode ser negativa")
    public Integer velocidadeContratada;

    @Schema(description = "Velocidade percebida pelo cliente em Mbps", example = "50")
    @PositiveOrZero(message = "Velocidade informada não pode ser negativa")
    public Integer velocidadeInformada;

    @Schema(description = "Cliente informa se possui sinal", example = "true")
    public Boolean possuiSinal;

    @Size(max = 255, message = "Endereço deve ter no máximo 255 caracteres")
    public String enderecoInstalacao;

    @Schema(description = "Indica necessidade de visita técnica", example = "false")
    public Boolean necessitaVisita;

}
