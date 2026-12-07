# Image légère : Alpine + Java 17 (JRE seulement)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Le .jar est produit par l'étape "Build & Test Maven" du pipeline
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
