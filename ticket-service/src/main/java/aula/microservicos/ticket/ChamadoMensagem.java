package aula.microservicos.ticket;

// Mensagem enviada para as filas kafka (somente id, nome do cliente e descricao do problema)
public record ChamadoMensagem(Integer id, String nomeCliente, String descricao) {
}
