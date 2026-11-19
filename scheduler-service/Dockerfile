FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -pl scheduler-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV RABBITMQ_HOST=rabbitmq
COPY --from=build /app/scheduler-service/target/*.jar app.jar
EXPOSE 8081
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "app.jar"]