# Controle de Gastos (v1)

Atividade 02. Uma lista de despesas com descrição, valor e data. A tela atualiza os lançamentos e o total após o cadastro ou a exclusão. Spring Boot 3, Spring Data JPA, H2, Thymeleaf e HTMX.

## Como rodar

Com Java 17 ou 21, abra o terminal na pasta do `pom.xml`. Na primeira execução o Maven Wrapper baixa o Maven e as dependências.

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS, use `sh ./mvnw spring-boot:run`. Abra [localhost:8080/gastos](http://localhost:8080/gastos).

O banco H2 fica na memória. Os lançamentos são descartados quando a aplicação é encerrada.

## Teste pelo navegador

1. Cadastre um gasto de R$ 35,90 com a descrição Mercado.
2. Cadastre um gasto de R$ 9,10 com a descrição Transporte. O total deve ficar em R$ 45,00.
3. Exclua Mercado. A lista e o total devem mudar sem recarregar a página.

## API REST

Use `http://localhost:8080` antes das rotas abaixo.

| Método | Rota | Resultado |
| --- | --- | --- |
| GET | `/api/gastos` | `200` com os gastos, do mais recente ao mais antigo |
| GET | `/api/gastos/{id}` | `200` com o gasto ou `404` |
| GET | `/api/gastos/resumo` | `200` com os gastos e o total |
| POST | `/api/gastos` | `201` com o gasto criado ou `400` |
| DELETE | `/api/gastos/{id}` | `204` ou `404` |

Para cadastrar pelo YARC ou Postman, envie um `POST` com `Content-Type: application/json` e o corpo abaixo. Use o ID recebido para consultar ou excluir.

```json
{
  "descricao": "Mercado",
  "valor": 35.90,
  "data": "2026-12-02"
}
```

## Testes

Execute `.\mvnw.cmd test` no Windows ou `sh ./mvnw test` no Linux/macOS. O teste de integração verifica o cadastro, a validação, a ordenação, a soma e a exclusão, incluindo as respostas HTMX.

[Roteiro da atividade](https://ricardotecpro.github.io/portal_jekyll/catalogo-projetos/javaweb-gastos-01-htmx/index.html)
