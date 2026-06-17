FROM maven:3.9.6-eclipse-temurin-21-jammy AS builder
WORKDIR /app

COPY pom.xml .
COPY api/pom.xml api/
COPY impl/pom.xml impl/

RUN mvn dependency:go-offline -B

COPY api/src api/src
COPY impl/src impl/src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /app/impl/target/impl-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]