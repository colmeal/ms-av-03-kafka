package aula.microservicos.ticket;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;

@OpenAPIDefinition(info = @Info(title = "Atendimento e Triagem de Chamados"))
@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {

    private final ChamadoRepository repo;
    private final HistoricoChamadoRepository historicoRepo;
    private final ChamadoKafkaProducer producer;

    // Injeção de dependência
    public ChamadoController(ChamadoRepository repo, HistoricoChamadoRepository historicoRepo,
            ChamadoKafkaProducer producer) {
        this.repo = repo;
        this.historicoRepo = historicoRepo;
        this.producer = producer;
    }

    // POST - http://localhost:8081/api/chamados
    // abre o chamado, registra na base e encaminha para a fila kafka da categoria
    @Operation(summary = "Abrir chamado", tags = { "chamados" })
    @PostMapping
    public ResponseEntity<Chamado> abrir(@Valid @RequestBody Chamado chamado) {

        chamado.id = null; // sempre INSERT
        chamado.status = Status.ABERTO;
        chamado.dataAbertura = LocalDateTime.now();

        Chamado novo = repo.save(chamado);
        historicoRepo.save(new HistoricoChamado(novo.id, "Chamado aberto - categoria " + novo.categoria));

        producer.encaminhar(novo);

        return new ResponseEntity<Chamado>(novo, HttpStatus.CREATED);
    }

    // GET - http://localhost:8081/api/chamados/1
    @Operation(summary = "Consultar chamado", tags = { "chamados" })
    @GetMapping("{id}")
    public ResponseEntity<Chamado> consultar(@PathVariable Integer id) {

        // pode ser que o chamado com o id informado não exista...
        Optional<Chamado> resultado = repo.findById(id);

        if (resultado.isPresent()) {
            return new ResponseEntity<Chamado>(resultado.get(), HttpStatus.OK);
        } else {
            throw new ChamadoInexistenteException();
        }
    }

    // GET - http://localhost:8081/api/chamados
    @Operation(summary = "Listar chamados", tags = { "chamados" })
    @GetMapping
    public ResponseEntity<Iterable<Chamado>> listar() {

        return new ResponseEntity<Iterable<Chamado>>(repo.findAll(), HttpStatus.OK);
    }

    // GET - http://localhost:8081/api/chamados/1/historico
    @Operation(summary = "Consultar histórico do chamado", tags = { "chamados" })
    @GetMapping("{id}/historico")
    public ResponseEntity<Iterable<HistoricoChamado>> historico(@PathVariable Integer id) {

        if (!repo.existsById(id)) {
            throw new ChamadoInexistenteException();
        }
        return new ResponseEntity<Iterable<HistoricoChamado>>(
                historicoRepo.findByChamadoIdOrderByIdAsc(id), HttpStatus.OK);
    }
}
