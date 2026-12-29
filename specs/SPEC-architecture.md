# Architecture

```mermaid
flowchart LR
  OVP[(Overpass API)] --> IMP[importer]
  IMP --> DB[(PostGIS)]
  DB --> BE[backend]
  BE -- /api --> FE[frontend in the browser]
  MAP[(basemap tiles)] --> FE
```

The importer writes, the backend reads. They share the database and nothing
else: no calls between them, and either can be stopped without the other.

## Modules

One Maven build, Java 25 and Spring Boot.

| Module | Content | Spec |
|---|---|---|
| `osm-mosques-database` | schema migrations, shared types | `SPEC-database.md` |
| `osm-mosques-importer` | job that loads OSM data | `SPEC-importer.md` |
| `osm-mosques-backend` | HTTP API | `SPEC-backend.md` |
| `osm-mosques-frontend` | Next.js web application | `SPEC-frontend.md` |

## Spring Modulith

Spring Modulith structures the source code of the Java applications; it is a
testbed for this style. It is not used for passing events.

- A module is a direct sub-package of the application's root package. Its
  types in that package are its interface; anything in sub-packages is
  internal.
- `package-info.java` names the modules it may use. `ModularityTests` fails the
  build on any other access or on a cycle, and writes module diagrams.
- New code goes into a feature module, not into layers such as `controller` or
  `repository`.
- Modules call each other directly.

## Build

    ./mvnw verify

It needs a JDK and Docker: the tests start a PostGIS container and the
frontend is built in a Node container. No Node on the host.

GitHub Actions runs the same command on every pull request and every push to
`main`.

Renovate proposes dependency updates as pull requests (`renovate.json`), every
day while the site is not yet public, one per dependency; packages released
together stay in one. Nothing is merged automatically. A new Java release is
taken by hand.

## Container images

`./build-images.sh` builds `osm-mosques/backend` and `osm-mosques/importer`
from the jars and `osm-mosques/frontend` from the standalone Next.js server,
and with `--push` publishes them to the registry named by `IMAGE_PREFIX`. The
backend migrates the database when it starts, so it runs before the first
import.

GitHub Actions publishes the images of every push to `main` that passes the
build to `ghcr.io/osmmosques/osm-mosques/`, tagged with date and commit and as
`latest`. A development instance builds its own images and does not need them.

The frontend and the backend are served from one address: a reverse proxy
passes `/api` to the backend and everything else to the frontend.
