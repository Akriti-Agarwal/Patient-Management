# STAGE 1: The "Builder"
# We use an image that includes BOTH the JDK and the Maven tool
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy the pom.xml first to download dependencies (this speeds up future builds)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build the JAR
COPY src ./src
RUN mvn clean package -DskipTests

# STAGE 2: The "Runner"
# We use a much smaller image that ONLY has the Java Runtime (no Maven needed here)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Pull the JAR from the builder stage into this clean image
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 4001
ENTRYPOINT ["java", "-jar", "app.jar"]