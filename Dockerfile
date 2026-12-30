# Estágio de build: compila e roda os testes
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# As dependências ficam em cache enquanto o pom.xml não mudar
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package

# Estágio de execução: só o JRE, com usuário sem privilégios
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
