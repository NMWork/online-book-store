
# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

# Copy Maven configuration first
COPY pom.xml ./pom.xml
COPY order-service/pom.xml ./order-service/pom.xml

# Download and cache dependencies
RUN mvn -f order-service/pom.xml dependency:go-offline

# Copy application source
COPY order-service/src ./order-service/src

# Build executable JAR
RUN mvn -f order-service/pom.xml package -DskipTests


# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /workspace/order-service/target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
