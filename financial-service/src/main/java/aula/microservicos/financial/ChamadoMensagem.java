package aula.microservicos.financial;

// Mensagem recebida da fila kafka chamado-financeiro (publicada pelo ticket-service)
public record ChamadoMensagem(Integer id, String nomeCliente, String descricao) {
}
