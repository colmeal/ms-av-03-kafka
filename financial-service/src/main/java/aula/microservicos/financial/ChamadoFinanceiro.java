package aula.microservicos.financial;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(name = "ChamadoFinanceiro", description = "Chamado financeiro recebido da fila chamado-financeiro")
@Entity
@Table(name = "TAB_CHAMADO_FINANCEIRO")
public class ChamadoFinanceiro {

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
    @Schema(description = "Identificação da fatura", example = "FAT-2026-0001")
    @Size(max = 50, message = "Número da fatura deve ter no máximo 50 caracteres")
    public String numeroFatura;

    @Schema(description = "Valor da fatura", example = "129.90")
    @PositiveOrZero(message = "Valor da fatura não pode ser negativo")
    public BigDecimal valorFatura;

    @Schema(description = "Data de vencimento (yyyy-MM-dd)", example = "2026-11-10")
    public LocalDate dataVencimento;

    @Schema(description = "Data em que foi paga (yyyy-MM-dd)", example = "2026-11-12")
    public LocalDate dataPagamento;

    @Schema(description = "PIX, BOLETO ou CARTAO", example = "PIX")
    @Enumerated(EnumType.STRING)
    public FormaPagamento formaPagamento;

}
