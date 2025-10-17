# syntax=docker/dockerfile:1.6
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src

COPY observability-starter/pom.xml observability-starter/pom.xml
COPY library-demo/pom.xml library-demo/pom.xml

RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f observability-starter/pom.xml dependency:go-offline

COPY observability-starter/ observability-starter/
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f observability-starter/pom.xml clean install


RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f library-demo/pom.xml dependency:go-offline
COPY library-demo/ library-demo/
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -f library-demo/pom.xml clean package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /src/library-demo/target/*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
