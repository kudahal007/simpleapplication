#Stage1: Extract layers from the springboot jar
FROM eclipse-temurin:21-jre-alpine-3.20 as builder
WORKDIR /builder
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} application.jar
RUN java -Djarmode=layertools -jar application.jar extract

#Stage 2: Build the final layered runtime image

FROM eclipse-temurin:21-jre-alpine-3.20
WORKDIR /app

#Create a non-root user for security best practices
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

#Copy layers in order of change frequency(least->most)
COPY --from=builder /builder/dependencies/ ./
COPY --from=builder /builder/spring-boot-loader/ ./
COPY --from=builder /builder/snapshot-dependencies/ ./
COPY --from=builder /builder/application/ ./

#Default environment variable (can be overridden at runtime)
ENV SERVER_PORT=8081
EXPOSE ${SERVER_PORT}

ENTRYPOINT ["java","-jar","application.jar"]