# Image Java 17 légère (JRE seulement, suffisant pour lancer le .jar)
FROM eclipse-temurin:17-jre

# Dossier de travail dans le conteneur
WORKDIR /app

# Copier le .jar construit par Maven
COPY target/*.jar app.jar

# Port du Booking Service
EXPOSE 8090

# Lancer l'application
ENTRYPOINT ["java", "-jar", "app.jar"]