# ---------- Build stage ----------
FROM gradle:8.10-jdk21-alpine AS builder

WORKDIR /app

# Copy everything into the image
COPY . .

# Build the fat jar (adjust if your task name is different)
RUN ./gradlew buildFatJar --no-daemon

# ---------- Run stage ----------
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the fat jar from the build stage
COPY --from=builder /app/build/libs/thsbd-server-all.jar app.jar

# Render sets PORT env; Ktor should read it
ENV PORT=8080
EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
