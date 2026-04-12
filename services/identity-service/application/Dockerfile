FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src
RUN chmod +x ./mvnw
RUN ./mvnw clean package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# We use *.jar so we don't have to know the exact versioned jar name
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8081
# Injecting SERVER_PORT to force Spring Boot to use 8081
ENV SERVER_PORT=8081
CMD ["java", "-jar", "app.jar"]
