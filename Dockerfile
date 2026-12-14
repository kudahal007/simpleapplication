# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /src

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src ./src
RUN ./mvnw -B -q package -DskipTests \
    && java -Djarmode=tools -jar target/*.jar extract --layers --destination /extracted

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S spring && adduser -S spring -G spring
USER spring
WORKDIR /app

COPY --from=build --chown=spring:spring /extracted/dependencies/ ./
COPY --from=build --chown=spring:spring /extracted/spring-boot-loader/ ./
COPY --from=build --chown=spring:spring /extracted/snapshot-dependencies/ ./
COPY --from=build --chown=spring:spring /extracted/application/ ./

EXPOSE 8080

# Clean, recommended ENTRYPOINT for Spring Boot 4
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "application.jar"]