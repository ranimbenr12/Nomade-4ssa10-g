# Image Java 17 légère (JRE seulement)
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copier le .jar construit par Maven (mvn clean package)
COPY target/*.jar app.jar

# Port du serveur Eureka
EXPOSE 8761

ENTRYPOINT ["java", "-jar", "app.jar"]
