# Etapa 1: Construcción
FROM gradle:8.5-jdk21 AS build
WORKDIR /app

# Copiar configuración de Gradle
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
RUN gradle dependencies --no-daemon

# Copiar código fuente y compilar SOLO el jar ejecutable (bootJar)
COPY src ./src
RUN gradle bootJar -x test --no-daemon

# Etapa 2: Ejecución
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copiar el único jar generado
COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
