#!/bin/sh -e
# Builds the container images of the backend and the importer, without running
# the tests; "--push" also pushes them. IMAGE_PREFIX and IMAGE_TAG (several,
# separated by spaces) name them, BASE_IMAGE replaces the Java runtime image,
# for example to pull it through a registry mirror.
cd "$(dirname "$0")"

./mvnw -B -q -DskipTests -pl osm-mosques-backend,osm-mosques-importer -am clean package

for module in backend importer
do
    for tag in ${IMAGE_TAG:-dev}
    do
        image="${IMAGE_PREFIX:-osm-mosques}/${module}:${tag}"
        docker build ${BASE_IMAGE:+--build-arg "BASE_IMAGE=${BASE_IMAGE}"} -t "${image}" "osm-mosques-${module}"
        if [ "${1:-}" = "--push" ]
        then
            docker push "${image}"
        fi
    done
done
