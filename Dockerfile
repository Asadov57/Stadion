# ============================================================
# Stage 1: Maven Build (Java 21)
# ============================================================
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Cache Maven dependencies first
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Build Spring Boot executable JAR
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ============================================================
# Stage 2: Lightweight JRE 21 Runtime (Render 512MB RAM friendly)
# ============================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run as non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=builder /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-Xms128m", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
