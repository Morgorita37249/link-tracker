FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY target/ai-agent-0.0.1.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
