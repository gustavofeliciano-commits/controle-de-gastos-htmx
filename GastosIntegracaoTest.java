package br.com.curso.gastos;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GastosIntegracaoTest {
    @Autowired
    private TestRestTemplate cliente;

    @Test
    void apiEFragmentosHtmxCompartilhamOsGastos() {
        var pagina = cliente.getForEntity("/gastos", String.class);
        assertThat(pagina.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pagina.getBody()).contains("Nenhum gasto cadastrado.", "hx-post", "htmx.min.js");
        assertThat(cliente.getForEntity("/webjars/htmx.org/2.0.4/dist/htmx.min.js", String.class)
                .getStatusCode()).isEqualTo(HttpStatus.OK);

        var invalido = enviar("/api/gastos", HttpMethod.POST, MediaType.APPLICATION_JSON, false,
                """
                {"descricao":"Mercado","valor":-2,"data":"2026-12-01"}
                """);
        assertThat(invalido.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        var criado = enviar("/api/gastos", HttpMethod.POST, MediaType.APPLICATION_JSON, false,
                """
                {"descricao":"Mercado","valor":12.30,"data":"2026-12-01"}
                """);
        assertThat(criado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        URI mercado = criado.getHeaders().getLocation();
        assertThat(mercado).isNotNull();

        var fragmento = enviar("/gastos", HttpMethod.POST, MediaType.APPLICATION_FORM_URLENCODED, true,
                "descricao=Onibus&valor=2.70&data=2026-12-02");
        assertThat(fragmento.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(fragmento.getBody()).contains("painel-gastos", "hx-delete", "Gasto cadastrado.", "15,00")
                .doesNotContain("<!doctype");
        assertThat(fragmento.getBody().indexOf("Onibus")).isLessThan(fragmento.getBody().indexOf("Mercado"));

        var resumo = cliente.getForEntity("/api/gastos/resumo", String.class);
        assertThat(resumo.getBody()).contains("Onibus", "Mercado", "\"total\":15.00");

        String mercadoWeb = mercado.getPath().substring(4) + "/excluir";
        var aposExcluir = enviar(mercadoWeb, HttpMethod.DELETE, null, true, null);
        assertThat(aposExcluir.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(aposExcluir.getBody()).contains("2,70", "Gasto excluído.").doesNotContain("Mercado");
        assertThat(cliente.getForEntity(mercado.getPath(), String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(enviar(mercado.getPath(), HttpMethod.DELETE, null, false, null).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    private ResponseEntity<String> enviar(String caminho, HttpMethod metodo, MediaType tipo,
                                          boolean htmx, String dados) {
        HttpHeaders headers = new HttpHeaders();
        if (tipo != null) {
            headers.setContentType(tipo);
        }
        if (htmx) {
            headers.set("HX-Request", "true");
        }
        return cliente.exchange(caminho, metodo, new HttpEntity<>(dados, headers), String.class);
    }
}
