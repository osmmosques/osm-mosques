# Backend

Spring Boot, read only, no accounts, no sessions.

## API

| Request | Answer | State |
|---|---|---|
| `GET /api/meta` | number of shown places, time of the data | implemented |
| `GET /api/tiles/{z}/{x}/{y}.mvt` | vector tile of shown places, clustered at low zoom | planned |
| `GET /api/places/{type}/{id}` | name, kind, tags for the details view, links to OSM | planned |

Health is at `/actuator/health` on the management port 9091.

## Structure

Application modules under `org.osmmosques.server`, each with its controller and
queries: `meta`, `place`, `tile`. None depends on another.

SQL through `JdbcClient`, no JPA: the work is spatial queries and tile
generation (`ST_AsMVT`), which are written in SQL anyway.

Tiles can be cached until the next successful import.
