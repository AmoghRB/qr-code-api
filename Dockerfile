# Packages the JAR built by Maven (mvn package) into an image with only a Java 17 runtime.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/qr-code-api.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
