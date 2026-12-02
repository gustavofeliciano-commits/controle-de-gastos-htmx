package br.com.curso.gastos.lancamento;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class GastoService {
    private final GastoRepository repository;

    public GastoService(GastoRepository repository) {
        this.repository = repository;
    }

    public List<Gasto> listar() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "data", "id"));
    }

    public Resumo resumo() {
        List<Gasto> gastos = listar();
        BigDecimal total = gastos.stream()
                .map(Gasto::getValor)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        return new Resumo(gastos, total);
    }

    public Gasto consultar(Long id) {
        return repository.findById(id).orElseThrow(GastoService::naoEncontrado);
    }

    @Transactional
    public Gasto criar(DadosGasto dados) {
        return repository.save(new Gasto(dados));
    }

    @Transactional
    public void excluir(Long id) {
        if (repository.removerPorId(id) == 0) {
            throw naoEncontrado();
        }
    }

    private static ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Gasto não encontrado.");
    }

    public record Resumo(List<Gasto> gastos, BigDecimal total) {
    }
}
