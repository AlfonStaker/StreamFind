
# Etapa 1: Construcción de la aplicación
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copiar archivos de Maven
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Dar permisos y descargar dependencias
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline

# Copiar el código fuente
COPY src ./src

# Construir el proyecto
RUN ./mvnw clean package -DskipTests

# Etapa 2: Ejecución de la aplicación
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Puerto utilizado por Render
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
