FROM maven:3.8-eclipse-temurin-8 AS build
WORKDIR /src
COPY pom.xml .
COPY models/pom.xml models/
COPY portal/pom.xml portal/
COPY rest/pom.xml rest/
COPY processor/pom.xml processor/
COPY verification/pom.xml verification/
COPY queue-reader/pom.xml queue-reader/
RUN mvn -B -pl processor -am dependency:go-offline -DskipTests || true
COPY models/src models/src
COPY processor/src processor/src
RUN mvn -B -pl processor -am -DskipTests package

FROM eclipse-temurin:8-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
RUN groupadd --system app && useradd --system --gid app --home-dir /app --shell /usr/sbin/nologin app
WORKDIR /app
COPY --from=build /src/processor/target/processor-*.jar /app/app.jar
USER app
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]
