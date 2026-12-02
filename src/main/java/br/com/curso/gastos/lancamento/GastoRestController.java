package br.com.curso.gastos.lancamento;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/gastos")
public class GastoRestController {
    private final GastoService service;

    public GastoRestController(GastoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Gasto> listar() {
        return service.listar();
    }

    @GetMapping("/resumo")
    public GastoService.Resumo resumo() {
        return service.resumo();
    }

    @GetMapping("/{id}")
    public Gasto consultar(@PathVariable Long id) {
        return service.consultar(id);
    }

    @PostMapping
    public ResponseEntity<Gasto> criar(@Valid @RequestBody DadosGasto dados) {
        Gasto gasto = service.criar(dados);
        var local = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(gasto.getId()).toUri();
        return ResponseEntity.created(local).body(gasto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
