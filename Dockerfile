
# Runtime stage
FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app

COPY modules-backend/host/build/libs/app.jar app.jar

# Expose port
EXPOSE 8180

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]