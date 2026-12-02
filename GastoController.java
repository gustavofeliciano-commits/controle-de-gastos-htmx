package br.com.curso.gastos.lancamento;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GastoController {
    private static final String PAGINA = "gastos/index";
    private final GastoService service;

    public GastoController(GastoService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/gastos";
    }

    @GetMapping("/gastos")
    public String gastos(Model model) {
        preencherPainel(model);
        model.addAttribute("formulario", novoFormulario());
        return PAGINA;
    }

    @PostMapping("/gastos")
    public String criar(@Valid @ModelAttribute("formulario") DadosGasto dados,
                        BindingResult validacao, @RequestHeader(name = "HX-Request", defaultValue = "false") boolean htmx,
                        Model model, RedirectAttributes redirect) {
        if (validacao.hasErrors()) {
            model.addAttribute("aviso", mensagemValidacao(validacao));
            preencherPainel(model);
            return htmx ? PAGINA + " :: painel" : PAGINA;
        }

        service.criar(dados);
        return aposAlterar(htmx, model, redirect, "Gasto cadastrado.");
    }

    @RequestMapping(path = "/gastos/{id}/excluir", method = {RequestMethod.POST, RequestMethod.DELETE})
    public String excluir(@PathVariable Long id,
                          @RequestHeader(name = "HX-Request", defaultValue = "false") boolean htmx,
                          Model model, RedirectAttributes redirect) {
        try {
            service.excluir(id);
        } catch (ResponseStatusException erro) {
            if (erro.getStatusCode() != HttpStatus.NOT_FOUND) {
                throw erro;
            }
            return aposAlterar(htmx, model, redirect, "Esse gasto já foi removido.");
        }
        return aposAlterar(htmx, model, redirect, "Gasto excluído.");
    }

    private String aposAlterar(boolean htmx, Model model, RedirectAttributes redirect, String aviso) {
        if (!htmx) {
            redirect.addFlashAttribute("aviso", aviso);
            return "redirect:/gastos";
        }
        model.addAttribute("aviso", aviso);
        model.addAttribute("formulario", novoFormulario());
        preencherPainel(model);
        return PAGINA + " :: painel";
    }

    private void preencherPainel(Model model) {
        var resumo = service.resumo();
        var moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
        model.addAttribute("gastos", resumo.gastos());
        model.addAttribute("total", moeda.format(resumo.total()));
        model.addAttribute("moeda", moeda);
    }

    private DadosGasto novoFormulario() {
        return new DadosGasto(null, null, LocalDate.now(ZoneId.of("America/Sao_Paulo")));
    }

    private String mensagemValidacao(BindingResult validacao) {
        var erro = validacao.getFieldError();
        if (erro == null) {
            return "Confira os dados do lançamento.";
        }
        if (erro.isBindingFailure()) {
            return "Confira o formato do valor ou da data.";
        }
        return erro.getDefaultMessage();
    }
}
