# IAIAIA Backend

API em Spring Boot com PostgreSQL. O frontend (Next.js) fica em outro repositório.

Versões e dependências estão no `pom.xml` e no `docker-compose.yml`: consulte lá em vez de assumir. Não atualize Spring Boot, Java ou PostgreSQL sem o usuário pedir.

## Como o projeto é organizado

- O código fica no pacote `com.iaiaia.backend`, em `src/main/java`.
- `src/main/resources/application.properties` tem a configuração da aplicação.
- `docker-compose.yml` sobe o PostgreSQL de desenvolvimento.

## Credenciais

- Ficam em `.env.development`, lido pelo Docker Compose e pelo Spring. Esse arquivo nunca entra no git.
- Ao criar uma variável nova, acrescente-a também no `.env.example`, sem o valor secreto.

## Convenções de trabalho

- Respostas e mensagens em português do Brasil.
- Commits no padrão Conventional Commits (`feat:`, `fix:`, `docs:`...).
- Antes de enviar uma mudança, rode `./mvnw verify` com o banco no ar (`docker compose up -d --wait`).
- O workflow `Gate remoto` roda o mesmo comando nos pull requests.
- Mantenha este arquivo sem versões nem números que mudem com o tempo.
