# IAIAIA Backend

API em Spring Boot com PostgreSQL. Precisa de Java 21 ou mais novo e do Docker.

Na primeira vez, crie o arquivo de credenciais e preencha a senha do banco local (ele não vai para o git):

```bash
cp .env.example .env.development
```

Rode os comandos dentro desta pasta:

```bash
docker compose up -d --wait        # sobe o banco
./mvnw spring-boot:run             # sobe a API em http://localhost:8080
```

- Status da API e do banco: http://localhost:8080/v1/status
- Saúde da API e do banco: http://localhost:8080/actuator/health
- Testes: `./mvnw test` (o banco precisa estar no ar)
- Parar o banco: `docker compose down` (os dados continuam no volume)
