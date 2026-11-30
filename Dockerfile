# ---------- Étape 1 : compilation ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# 1. Le wrapper Maven et le pom.xml : changent rarement
COPY mvnw pom.xml ./
COPY .mvn .mvn

# 2. Télécharger les dépendances (mis en cache tant que le pom.xml ne change pas)
RUN ./mvnw -B dependency:go-offline

# 3. Le code source : change souvent
COPY src src

# 4. Compiler et produire le .jar
RUN ./mvnw -B package -DskipTests

# ---------- Étape 2 : exécution ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Un utilisateur sans privilèges pour faire tourner l'application
RUN groupadd --system rdv && useradd --system --gid rdv --no-create-home rdv

# On ne récupère QUE le .jar produit par l'étape « build »
COPY --from=build /app/target/*.jar app.jar

USER rdv
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -fs http://localhost:8080/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
