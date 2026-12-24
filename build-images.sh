#!/bin/sh -e
# Builds the container images of the backend and the importer, without running
# the tests; "--push" also pushes them. IMAGE_PREFIX and IMAGE_TAG (several,
# separated by spaces) name them, BASE_IMAGE replaces the Java runtime image,
# for example to pull it through a registry mirror.
cd "$(dirname "$0")"

./mvnw -B -q -DskipTests -pl osm-mosques-backend,osm-mosques-importer -am clean package

for module in backend importer
do
    tags=""
    for tag in ${IMAGE_TAG:-dev}
    do
        tags="${tags} ${IMAGE_PREFIX:-osm-mosques}/${module}:${tag}"
    done

    # One build for all tags, so that they name the same image.
    docker build --provenance=false ${BASE_IMAGE:+--build-arg "BASE_IMAGE=${BASE_IMAGE}"} \
        $(printf -- '-t %s ' ${tags}) "osm-mosques-${module}"

    if [ "${1:-}" = "--push" ]
    then
        for image in ${tags}
        do
            docker push "${image}"
        done
    fi
done
