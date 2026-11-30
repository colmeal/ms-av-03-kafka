package aula.microservicos.ticket;

import org.springframework.data.repository.CrudRepository;

public interface HistoricoChamadoRepository extends CrudRepository<HistoricoChamado, Integer> {

    // consulta derivada: historico do chamado em ordem cronologica
    Iterable<HistoricoChamado> findByChamadoIdOrderByIdAsc(Integer chamadoId);
}
