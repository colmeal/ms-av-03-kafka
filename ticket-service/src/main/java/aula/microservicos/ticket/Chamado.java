package aula.microservicos.ticket;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(name = "Chamado", description = "Chamado aberto pelo cliente")
@Entity
@Table(name = "TAB_CHAMADO")
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CHAMADO")
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    public Integer id;

    @NotBlank(message = "Nome do cliente é obrigatório")
    @Size(max = 150, message = "Nome do cliente deve ter no máximo 150 caracteres")
    public String nomeCliente;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    public String email;

    @NotBlank(message = "Telefone é obrigatório")
    public String telefone;

    @Schema(description = "TECNICO ou FINANCEIRO", example = "TECNICO")
    @NotNull(message = "Categoria é obrigatória (TECNICO ou FINANCEIRO)")
    @Enumerated(EnumType.STRING)
    public Categoria categoria;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres")
    @Column(length = 1000)
    public String descricao;

    @Schema(description = "ABERTO ou FECHADO", accessMode = Schema.AccessMode.READ_ONLY)
    @Enumerated(EnumType.STRING)
    public Status status;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    public LocalDateTime dataAbertura;

}
