# ---------- Etape 1 : compilation avec Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Dependances d'abord (mises en cache tant que le pom ne change pas)
COPY pom.xml .
RUN mvn -q dependency:go-offline

# Puis le code source
COPY src ./src
RUN mvn -q package -DskipTests

# ---------- Etape 2 : image finale legere (JRE seulement) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]