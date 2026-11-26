FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/employee-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
USER 10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
