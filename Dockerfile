# Stage 1: Build the application
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Create the lean runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app
# Copy the built jar from the build stage
COPY --from=build /app/target/startupvalidation-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# Run application with increased max heap size (helps in constrained environments like Render)
ENTRYPOINT ["java", "-Xmx350m", "-jar", "app.jar"]