FROM openjdk:21-slim as build
WORKDIR /app
COPY . .

RUN chmod +x mvnw

RUN ./mvnw clean install -DskipTests

FROM openjdk:21-slim

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar


ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
