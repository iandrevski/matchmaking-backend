# Sportify backend: се гради во еден контејнер (Maven), а работи во мал контејнер само со Java

# ---------- 1. build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# прво само pom.xml: зависностите се кешираат и не се симнуваат при секоја промена на кодот
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
RUN mvn -q -B package -DskipTests

# ---------- 2. run ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
# не работи како root; папка за сликите од терените
RUN useradd --system --uid 1001 sportify \
    && mkdir -p /app/uploads \
    && chown sportify /app/uploads
COPY --from=build /app/target/matchmaking-backend-0.0.1-SNAPSHOT.jar app.jar
USER sportify
EXPOSE 8090
ENV SPRING_PROFILES_ACTIVE=prod
# натпреварите се во македонско време (LocalDateTime), а контејнерот е по UTC
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Duser.timezone=Europe/Skopje", "-jar", "app.jar"]