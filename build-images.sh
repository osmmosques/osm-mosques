#!/bin/sh -e
# Builds the container images of the backend and the importer, without running
# the tests. IMAGE_PREFIX and IMAGE_TAG name them, BASE_IMAGE replaces the Java
# runtime image, for example to pull it through a registry mirror.
cd "$(dirname "$0")"

./mvnw -B -q -DskipTests -pl osm-mosques-backend,osm-mosques-importer -am clean package

for module in backend importer
do
    docker build ${BASE_IMAGE:+--build-arg "BASE_IMAGE=${BASE_IMAGE}"} \
        -t "${IMAGE_PREFIX:-osm-mosques}/${module}:${IMAGE_TAG:-dev}" "osm-mosques-${module}"
done
