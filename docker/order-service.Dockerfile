FROM eclipse-temurin:21-jre
WORKDIR /app
COPY order-service/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
