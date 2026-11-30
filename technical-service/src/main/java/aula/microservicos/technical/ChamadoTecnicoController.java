package aula.microservicos.technical;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;

@OpenAPIDefinition(info = @Info(title = "Atendimento Técnico"))
@RestController
@RequestMapping("/api/chamados/tecnico")
public class ChamadoTecnicoController {

    private final ChamadoTecnicoRepository repo;

    // Injeção de dependência
    public ChamadoTecnicoController(ChamadoTecnicoRepository repo) {
        this.repo = repo;
    }

    // PUT - http://localhost:8082/api/chamados/tecnico/1
    // atualiza os dados tecnicos (id, nomeCliente e descricao vieram da fila e nao sao alterados)
    @Operation(summary = "Atualizar os dados do chamado técnico", tags = { "tecnico" })
    @PutMapping("{id}")
    public ResponseEntity<ChamadoTecnico> atualizar(@PathVariable Integer id,
            @Valid @RequestBody ChamadoTecnico dados) {

        Optional<ChamadoTecnico> resultado = repo.findById(id);

        if (resultado.isEmpty()) {
            throw new ChamadoInexistenteException();
        }

        ChamadoTecnico chamado = resultado.get();
        chamado.tipoConexao = dados.tipoConexao;
        chamado.velocidadeContratada = dados.velocidadeContratada;
        chamado.velocidadeInformada = dados.velocidadeInformada;
        chamado.possuiSinal = dados.possuiSinal;
        chamado.enderecoInstalacao = dados.enderecoInstalacao;
        chamado.necessitaVisita = dados.necessitaVisita;

        return new ResponseEntity<ChamadoTecnico>(repo.save(chamado), HttpStatus.OK);
    }

    // GET - http://localhost:8082/api/chamados/tecnico/1
    @Operation(summary = "Consultar chamado técnico", tags = { "tecnico" })
    @GetMapping("{id}")
    public ResponseEntity<ChamadoTecnico> consultar(@PathVariable Integer id) {

        Optional<ChamadoTecnico> resultado = repo.findById(id);

        if (resultado.isPresent()) {
            return new ResponseEntity<ChamadoTecnico>(resultado.get(), HttpStatus.OK);
        } else {
            throw new ChamadoInexistenteException();
        }
    }

    // GET - http://localhost:8082/api/chamados/tecnico
    @Operation(summary = "Listar chamados técnicos", tags = { "tecnico" })
    @GetMapping
    public ResponseEntity<Iterable<ChamadoTecnico>> listar() {

        return new ResponseEntity<Iterable<ChamadoTecnico>>(repo.findAll(), HttpStatus.OK);
    }
}
