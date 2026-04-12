FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY application/pom.xml ./
COPY application/src ./src

RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/application-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8085
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
