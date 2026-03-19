# =============================================
# Dockerfile - Desafio Itaú
# Build: docker build -t desafio-itau .
# Run:   docker run -p 8080:8080 desafio-itau
# =============================================

# Estágio 1: Build com Maven
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Estágio 2: Imagem final enxuta
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/desafio-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
