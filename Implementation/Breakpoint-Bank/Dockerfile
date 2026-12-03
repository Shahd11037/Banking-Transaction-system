# Stage 1: Build executable Spring Boot JAR with Maven
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

# Stage 2: Minimal JRE runtime image
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN mkdir -p /app/exports /app/logs
COPY --from=builder /build/target/bank-system-1.0.0.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
