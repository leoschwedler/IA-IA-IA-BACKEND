# IAIAIA Backend

API em Spring Boot com PostgreSQL. Precisa de Java 21 ou mais novo e do Docker.

Rode os comandos dentro desta pasta:

```bash
cp .env.example .env.development   # só na primeira vez; depois preencha a senha
docker compose up -d --wait        # sobe o banco
./mvnw spring-boot:run             # sobe a API em http://localhost:8080
```

- Saúde da API e do banco: http://localhost:8080/actuator/health
- Testes: `./mvnw test` (o banco precisa estar no ar)
- Parar o banco: `docker compose down` (os dados continuam no volume)
