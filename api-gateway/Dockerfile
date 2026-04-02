# Use a lightweight Java runtime
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy the JAR from your LOCAL target folder (built by IntelliJ)
COPY target/api-gateway-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 4004

ENTRYPOINT ["java", "-jar", "app.jar"]