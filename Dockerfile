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
# Stage 2: Lightweight JRE 21 Runtime (Hugging Face Spaces / Docker)
# ============================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Hugging Face Spaces runs containers with UID 1000
RUN adduser -D -u 1000 user
COPY --from=builder /app/target/*.jar app.jar
RUN chown user:user app.jar
USER user

ENV PORT=7860
EXPOSE 7860

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-Xms128m", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
