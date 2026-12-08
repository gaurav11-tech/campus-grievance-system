# ============================================================
# MULTI-STAGE DOCKERFILE FOR SPRING BOOT BACKEND
# ============================================================

# Stage 1: Build JAR using JDK 17
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY mvnw .
COPY mvnw.cmd .
COPY .mvn .mvn
COPY src src
RUN ./mvnw clean package -DskipTests

# Stage 2: Runtime Environment using JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN mkdir -p uploads/complaints
COPY --from=builder /app/target/campus-grievance-backend-1.0.0.jar app.jar

EXPOSE 8081

# Default environment variables (Override at container runtime)
ENV DB_URL=jdbc:mysql://db:3306/campus_grievance_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true \
    DB_USERNAME=root \
    DB_PASSWORD=root_password \
    JWT_SECRET=404E635266556A586E3272357538782F413F4428472B4B6250655368566D5970 \
    JWT_EXPIRATION=86400000 \
    ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000

ENTRYPOINT ["java", "-jar", "app.jar"]
