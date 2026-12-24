# Packages the jar built by Maven; see ../build-images.sh.
ARG BASE_IMAGE=eclipse-temurin:25-jre-alpine
FROM ${BASE_IMAGE}
RUN addgroup -S app && adduser -S -G app app
COPY target/osm-mosques-backend-*.jar /app/app.jar
USER app
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
