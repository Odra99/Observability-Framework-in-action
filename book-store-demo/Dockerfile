# syntax=docker/dockerfile:1.6
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src

COPY observability-starter/pom.xml observability-starter/pom.xml
COPY book-store-demo/pom.xml book-store-demo/pom.xml

RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f observability-starter/pom.xml dependency:go-offline

COPY observability-starter/ observability-starter/
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f observability-starter/pom.xml clean install

RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f book-store-demo/pom.xml dependency:go-offline
COPY book-store-demo/ book-store-demo/
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f book-store-demo/pom.xml clean package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /src/book-store-demo/target/*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
