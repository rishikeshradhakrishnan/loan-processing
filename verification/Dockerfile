FROM maven:3.8-eclipse-temurin-8 AS build
WORKDIR /src
COPY pom.xml .
COPY models/pom.xml models/
COPY portal/pom.xml portal/
COPY rest/pom.xml rest/
COPY processor/pom.xml processor/
COPY verification/pom.xml verification/
COPY queue-reader/pom.xml queue-reader/
RUN mvn -B -pl verification -am dependency:go-offline -DskipTests || true
COPY models/src models/src
COPY verification/src verification/src
RUN mvn -B -pl verification -am -DskipTests package

FROM eclipse-temurin:8-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
RUN groupadd -r app && useradd -r -g app -d /app -s /sbin/nologin app
WORKDIR /app
COPY --from=build /src/verification/target/verification-*.jar /app/app.jar
USER app
EXPOSE 8083
ENTRYPOINT ["java","-jar","/app/app.jar"]
