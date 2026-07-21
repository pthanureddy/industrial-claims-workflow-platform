FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./
RUN mvn --batch-mode dependency:go-offline
COPY src ./src
RUN mvn --batch-mode -Pproduction -DskipTests package

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S claims && adduser -S claims -G claims
WORKDIR /app
COPY --from=build /workspace/target/industrial-claims-workflow-platform-*.jar app.jar
USER claims
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
