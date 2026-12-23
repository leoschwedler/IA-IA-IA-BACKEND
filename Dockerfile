# Etapa 1: compila o projeto e gera o .jar.
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app

# Baixa as dependências antes do código, para o Docker reaproveitar o cache.
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Os testes precisam do banco no ar, por isso rodam no Gate remoto e não aqui.
COPY src ./src
RUN mvn -B package -DskipTests

# Etapa 2: imagem final, só com o Java e o .jar.
FROM eclipse-temurin:21-jre
WORKDIR /app

# A aplicação não roda como root.
RUN useradd --system --no-create-home app
COPY --from=build /app/target/*.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
