FROM eclipse-temurin:25-jre

# Set working directory
WORKDIR /app

# Copy jar file
COPY target/startupvalidation-0.0.1-SNAPSHOT.jar app.jar

# Expose Spring Boot port
EXPOSE 8080

# Run application with increased max heap size (helps in constrained environments like Render)
ENTRYPOINT ["java", "-Xmx350m", "-jar", "app.jar"]