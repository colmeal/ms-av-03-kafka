package aula.microservicos.technical;

// Mensagem recebida da fila kafka chamado-tecnico (publicada pelo ticket-service)
public record ChamadoMensagem(Integer id, String nomeCliente, String descricao) {
}
