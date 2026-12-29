#!/bin/sh -e
# Builds the container images of the backend, the importer and the frontend,
# without running the tests; "--push" also pushes them. IMAGE_PREFIX and
# IMAGE_TAG (several, separated by spaces) name them. BASE_IMAGE replaces the
# Java runtime image and NODE_IMAGE the Node image, for example to pull them
# through a registry mirror.
cd "$(dirname "$0")"

./mvnw -B -q -DskipTests -pl osm-mosques-backend,osm-mosques-importer,osm-mosques-frontend -am \
    ${NODE_IMAGE:+"-Dnode.image=${NODE_IMAGE}"} clean package

for module in backend importer frontend
do
    tags=""
    for tag in ${IMAGE_TAG:-dev}
    do
        tags="${tags} ${IMAGE_PREFIX:-osm-mosques}/${module}:${tag}"
    done

    base="${BASE_IMAGE:-}"
    [ "${module}" = frontend ] && base="${NODE_IMAGE:-}"

    # One build for all tags, so that they name the same image.
    # The source label links a published package to the repository.
    docker build --provenance=false \
        --label "org.opencontainers.image.source=https://github.com/osmmosques/osm-mosques" \
        --label "org.opencontainers.image.revision=$(git rev-parse HEAD)" \
        ${base:+--build-arg "BASE_IMAGE=${base}"} \
        $(printf -- '-t %s ' ${tags}) "osm-mosques-${module}"

    if [ "${1:-}" = "--push" ]
    then
        for image in ${tags}
        do
            docker push "${image}"
        done
    fi
done
