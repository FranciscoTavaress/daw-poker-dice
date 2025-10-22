
# Runtime stage
FROM openjdk:21-jdk-slim
WORKDIR /app

COPY modules/host/build/libs/app.jar app.jar

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]