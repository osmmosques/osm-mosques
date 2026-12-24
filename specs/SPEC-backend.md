# Backend

Spring Boot, read only, no accounts, no sessions.

## API

| Request | Answer | State |
|---|---|---|
| `GET /api/meta` | number of shown places, time of the data | implemented |
| `GET /api/tiles/{z}/{x}/{y}.mvt` | vector tile of shown places, clustered at low zoom | implemented |
| `GET /api/places/{type}/{id}` | name, kind, tags for the details view, links to OSM | planned |

Health is at `/actuator/health` on the management port 9091.

## Structure

Application modules under `org.osmmosques.server`, each with its controller and
queries: `meta`, `place`, `tile`. None depends on another.

SQL through `JdbcClient`, no JPA: the work is spatial queries and tile
generation (`ST_AsMVT`), which are written in SQL anyway.

## Tiles

Zoom 0 to 14; the map scales the tiles up beyond that. One layer, `places`.
A feature is one place (`type`, `id`, `name`) or, below zoom 10, a cluster of
the places in one of 8 x 8 cells of the tile (`count`). A tile without places
is answered with 204.

Tiles may be cached for five minutes. Caching until the next successful import
is a possible refinement; the whole-world tile takes under a second to
generate.
