# Estágio 1: Build com Maven
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copia o arquivo de dependências primeiro (para aproveitar o cache do Docker)
COPY pom.xml .

# Baixa as dependências (Isso evita baixar a internet toda vez que você muda o código Java)
RUN mvn dependency:go-offline

# Copia o código fonte
COPY src ./src

# Compila o projeto e cria o JAR
RUN mvn clean package -DskipTests

# Estágio 2: Imagem final para execução
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copia apenas o JAR gerado no estágio anterior
COPY --from=builder /app/target/java-producer-1.0-SNAPSHOT.jar app.jar

# Comando para rodar a aplicação
CMD ["java", "-jar", "app.jar"]