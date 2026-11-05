# ==========================================
# Stage 1: Build Stage (Maven + Eclipse Temurin JDK 21)
# ==========================================
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven wrapper files and pom.xml first for layer caching
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Normalize line endings and grant executable permissions to mvnw
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Copy application source code
COPY src/ ./src/

# Build application package using Maven wrapper (skipping unit/integration tests during image build)
RUN ./mvnw clean package -DskipTests

# ==========================================
# Stage 2: Runtime Stage (Eclipse Temurin Java 21 JRE)
# ==========================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Create upload directory for persistent volume mount
RUN mkdir -p /app/uploads

# Copy the generated Spring Boot JAR from build stage
COPY --from=build /app/target/vendor-management-0.0.1-SNAPSHOT.jar app.jar

# Dynamic port injected by Railway (defaults to 8080)
EXPOSE 8080

# Configure default upload directory matching Railway persistent volume mount
ENV UPLOAD_DIR=/app/uploads

# Start application using Railway dynamic $PORT injection
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT:-8080} -jar app.jar"]
