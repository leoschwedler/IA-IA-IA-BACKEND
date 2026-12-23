# IAIAIA Backend

API em Spring Boot com PostgreSQL. O frontend (Next.js) fica em outro repositório.

Versões e dependências estão no `pom.xml` e no `docker-compose.yml`: consulte lá em vez de assumir. Não atualize Spring Boot, Java ou PostgreSQL sem o usuário pedir.

## Como o projeto é organizado

O código fica em `src/main/java`, no pacote `com.iaiaia.backend`, separado **por rota**: cada rota tem a própria pasta, com as camadas dentro dela.

```
com.iaiaia.backend
├── exception/           ← tratamento de erros, comum a todas as rotas
│   ├── GlobalExceptionHandler
│   └── ApiException
└── status/              ← uma pasta por rota (aqui, /v1/status)
    ├── controller/
    ├── service/
    ├── repository/
    ├── domain/
    ├── mapper/
    ├── request/
    └── response/
```

| Pasta | O que vai nela |
| --- | --- |
| `controller` | Recebe a requisição HTTP, chama o service e devolve o response. Sem regra de negócio. |
| `service` | Regras de negócio e transações (`@Transactional`). Lança `ApiException` quando uma regra falha. |
| `repository` | Acesso ao banco. Só o service o utiliza. |
| `domain` | Os objetos do negócio: entidades JPA e, se precisar, records internos. Nunca saem na resposta da API. |
| `mapper` | Converte request em domain e domain em response. Sem regra de negócio nem acesso ao banco. |
| `request` | Records com os dados que a API recebe. |
| `response` | Records com os dados que a API devolve. |

- O caminho de uma chamada é sempre `controller → service → repository`, com o mapper usado pelo service.
- Crie só as pastas que a rota usa: uma rota sem corpo de entrada não tem `request`.
- Toda rota começa com a versão: `/v1/...`.
- `src/main/resources/application.properties` tem a configuração da aplicação, e `docker-compose.yml` sobe o PostgreSQL de desenvolvimento.

Use a rota `status` como modelo ao criar uma nova.

## Acesso ao banco

- Sempre com Spring Data JPA: a entidade fica em `domain` e a interface em `repository`, estendendo `JpaRepository`. Não use `JdbcClient`, `JdbcTemplate` nem `EntityManager` no código da aplicação.
- Prefira métodos derivados do nome (`findByEmail`). Quando o nome ficar longo ou não bastar, use `@Query` com JPQL. SQL nativo só se o JPQL não resolver.
- Para views somente leitura, use `@Immutable` e `@Subselect` na entidade (assim o Hibernate não a trata como tabela) e estenda `Repository`, que não oferece `save` nem `delete`. É o caso da rota `status`, que lê views de sistema do PostgreSQL.
- Os testes E2E podem usar `JdbcClient` para conferir o banco sem depender do código testado.

## Erros

- Todo erro das rotas passa pelo `GlobalExceptionHandler`, que responde no formato `ProblemDetail` (`application/problem+json`).
- Não use `try/catch` no controller para montar resposta de erro, nem crie outro `@RestControllerAdvice`.
- Para um erro esperado, lance `new ApiException(HttpStatus.X, "mensagem para o cliente")` no service.
- Um erro não previsto vira 500 com mensagem genérica, e o detalhe vai só para o log. Nunca exponha SQL, nome de classe ou stack trace na resposta.
- Um tipo novo de erro ganha um método no `GlobalExceptionHandler` e um teste em `GlobalExceptionHandlerTest`.

## Testes

**Toda rota criada deve ter um teste E2E**, que acessa o servidor e o banco de verdade. Uma rota sem ele não está pronta.

- Fica na pasta da rota, em `src/test/java`, com o nome `<Rota>E2ETest`. Use o `StatusE2ETest` como modelo.
- Sobe o servidor com `@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)` e chama a rota por HTTP com `RestTestClient`.
- Usa o PostgreSQL do `docker-compose.yml`. Não use mocks, `MockMvc` nem banco em memória no E2E.
- Cobre cada método HTTP da rota: o caso de sucesso e os erros esperados.
- Em rota que grava, confira o resultado direto no banco. O teste cria os próprios dados e apaga só o que criou, porque o banco é o mesmo do desenvolvimento e `@Transactional` no teste não desfaz o que o servidor gravou.
- Testes com mock podem existir como complemento, nunca no lugar do E2E.

## Lombok

- `@RequiredArgsConstructor` com campos `private final` para injetar dependências. Não use `@Autowired` em campos.
- `@Slf4j` para log.
- Em entidades JPA, use `@Getter` e, se precisar, `@Setter`. Nunca `@Data`, que gera `equals`, `hashCode` e `toString` problemáticos em entidades.
- Request, response e objetos internos imutáveis são `record`, sem Lombok.

## Credenciais

- As do banco local ficam em `.env.development`, lido pelo Docker Compose e pelo Spring. Ele não vai para o git: cada pessoa cria o seu a partir do `.env.example`.
- O `.env.example` é o único `.env*` que vai para o git: tem as mesmas variáveis, com a senha vazia. Ao criar uma variável, inclua-a nos dois arquivos.
- Nunca coloque senha, chave de API ou qualquer credencial real no `.env.example`. Em produção, os valores vêm de variáveis de ambiente, que têm prioridade sobre o arquivo.
- O `Gate remoto` cria o próprio `.env.development` a partir do `.env.example`.

## Convenções de trabalho

- Respostas e mensagens em português do Brasil.
- Commits no padrão Conventional Commits (`feat:`, `fix:`, `docs:`...).
- Antes de enviar uma mudança, rode `./mvnw verify` com o banco no ar (`docker compose up -d --wait`).
- O workflow `Gate remoto` roda o mesmo comando nos pull requests.
- Mantenha este arquivo sem versões nem números que mudem com o tempo.
