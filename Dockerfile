# Stage 1: Build the JAR using Maven and Java 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the app on a lightweight Alpine JRE image
FROM eclipse-temurin:17-jre
#FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/zbasu-mpulse-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]