#!/bin/sh
# Runs a command in the Node container, on this module's directory.
# Usage: NODE_IMAGE=node:26-alpine ./docker-node.sh npm ...
set -eu
cd "$(dirname "$0")"
exec docker run --rm --init \
    --user "$(id -u):$(id -g)" \
    -e HOME=/tmp -e NEXT_TELEMETRY_DISABLED=1 -e BACKEND_URL \
    ${PUBLISH_PORT:+-p "127.0.0.1:${PUBLISH_PORT}:3000"} \
    -v "$PWD:/work" -w /work \
    "${NODE_IMAGE:-node:26-alpine}" "$@"
