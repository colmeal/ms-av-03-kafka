package aula.microservicos.financial;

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

@OpenAPIDefinition(info = @Info(title = "Atendimento Financeiro"))
@RestController
@RequestMapping("/api/chamados/financeiro")
public class ChamadoFinanceiroController {

    private final ChamadoFinanceiroRepository repo;

    // Injeção de dependência
    public ChamadoFinanceiroController(ChamadoFinanceiroRepository repo) {
        this.repo = repo;
    }

    // PUT - http://localhost:8083/api/chamados/financeiro/1
    // atualiza os dados financeiros (id, nomeCliente e descricao vieram da fila e nao sao alterados)
    @Operation(summary = "Atualizar os dados do chamado financeiro", tags = { "financeiro" })
    @PutMapping("{id}")
    public ResponseEntity<ChamadoFinanceiro> atualizar(@PathVariable Integer id,
            @Valid @RequestBody ChamadoFinanceiro dados) {

        Optional<ChamadoFinanceiro> resultado = repo.findById(id);

        if (resultado.isEmpty()) {
            throw new ChamadoInexistenteException();
        }

        ChamadoFinanceiro chamado = resultado.get();
        chamado.numeroFatura = dados.numeroFatura;
        chamado.valorFatura = dados.valorFatura;
        chamado.dataVencimento = dados.dataVencimento;
        chamado.dataPagamento = dados.dataPagamento;
        chamado.formaPagamento = dados.formaPagamento;

        return new ResponseEntity<ChamadoFinanceiro>(repo.save(chamado), HttpStatus.OK);
    }

    // GET - http://localhost:8083/api/chamados/financeiro/1
    @Operation(summary = "Consultar chamado financeiro", tags = { "financeiro" })
    @GetMapping("{id}")
    public ResponseEntity<ChamadoFinanceiro> consultar(@PathVariable Integer id) {

        Optional<ChamadoFinanceiro> resultado = repo.findById(id);

        if (resultado.isPresent()) {
            return new ResponseEntity<ChamadoFinanceiro>(resultado.get(), HttpStatus.OK);
        } else {
            throw new ChamadoInexistenteException();
        }
    }

    // GET - http://localhost:8083/api/chamados/financeiro
    @Operation(summary = "Listar chamados financeiros", tags = { "financeiro" })
    @GetMapping
    public ResponseEntity<Iterable<ChamadoFinanceiro>> listar() {

        return new ResponseEntity<Iterable<ChamadoFinanceiro>>(repo.findAll(), HttpStatus.OK);
    }
}
