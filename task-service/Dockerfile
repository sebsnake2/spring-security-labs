FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -pl task-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV RABBITMQ_HOST=rabbitmq
ENV SCHEDULER_REST_URL=http://scheduler-service:8081
ENV SCHEDULER_GRPC_HOST=scheduler-service
ENV SCHEDULER_GRPC_PORT=9090
COPY --from=build /app/task-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]