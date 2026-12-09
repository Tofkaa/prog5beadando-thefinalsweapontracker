FROM eclipse-temurin:25-jdk-alpine AS build

WORKDIR /app
COPY --chmod=755 mvnw ./mvnw
COPY .mvn/ .mvn/
COPY pom.xml .
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B package

FROM eclipse-temurin:25-jre-alpine

WORKDIR /app
COPY --from=build /app/target/finals-tracker-*.jar app.jar
USER 10001
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
