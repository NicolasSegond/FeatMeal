FROM eclipse-temurin:21-jdk AS deps
WORKDIR /build
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -B -q dependency:go-offline

# Développement : compile et lance les sources, relancé par docker compose watch. Port 5005 = débogueur.
FROM deps AS dev
COPY src src
EXPOSE 8080 5005
CMD ["./mvnw", "-B", "-q", "spring-boot:run", "-Dspring-boot.run.jvmArguments=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"]

FROM deps AS build
COPY src src
# Les tests ont besoin de Docker (Testcontainers) : ils se lancent avec ./mvnw verify, pas ici.
RUN ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/fitmeal-backend-*.jar app.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
