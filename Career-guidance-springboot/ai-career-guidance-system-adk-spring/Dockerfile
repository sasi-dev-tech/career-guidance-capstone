
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml ./
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /app/target/ai-career-guidance-system-adk-spring-*.jar ./app.jar
COPY student-memory.json ./student-memory.json

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
