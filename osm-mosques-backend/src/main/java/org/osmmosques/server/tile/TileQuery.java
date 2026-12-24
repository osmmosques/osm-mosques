package org.osmmosques.server.tile;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * The shown places of one tile, as layer {@code places}. A feature is either one
 * place ({@code type}, {@code id}, {@code name}) or a cluster ({@code count}).
 */
@Repository
class TileQuery {

    /** Below this zoom, places that are close together are one cluster. */
    static final int FIRST_UNCLUSTERED_ZOOM = 10;

    /** Cluster cells along one side of a tile. */
    private static final int CELLS = 8;

    // A place belongs to exactly one tile: west and south edges count, east and
    // north edges belong to the neighbour.
    private static final String PLACES = """
            WITH bounds AS (
                SELECT env, ST_XMin(env) AS west, ST_XMax(env) AS east,
                       ST_YMin(env) AS south, ST_YMax(env) AS north
                  FROM (SELECT ST_TileEnvelope(:z, :x, :y) AS env) e),
            places AS (
                SELECT p.osm_type, p.osm_id, p.name, ST_Transform(p.geom, 3857) AS point
                  FROM osm.place p, bounds b
                 WHERE p.visibility = 'SHOWN' AND p.geom && ST_Transform(b.env, 4326)),
            inside AS (
                SELECT p.*, ST_X(point) AS px, ST_Y(point) AS py
                  FROM places p, bounds b
                 WHERE ST_X(point) >= b.west AND ST_X(point) < b.east
                   AND ST_Y(point) >= b.south AND ST_Y(point) < b.north)
            """;

    private static final String SINGLE = PLACES + """
            SELECT ST_AsMVT(f, 'places', 4096, 'geom')
              FROM (SELECT lower(osm_type) AS type, osm_id AS id, name,
                           ST_AsMVTGeom(point, b.env, 4096, 0, false) AS geom
                      FROM inside, bounds b) f
            """;

    private static final String CLUSTERED = PLACES + """
            , cells AS (
                SELECT count(*) AS n, avg(px) AS px, avg(py) AS py,
                       min(osm_type) AS osm_type, min(osm_id) AS osm_id, min(name) AS name
                  FROM inside, bounds b
                 GROUP BY floor((px - b.west) / (b.east - b.west) * :cells),
                          floor((py - b.south) / (b.north - b.south) * :cells))
            SELECT ST_AsMVT(f, 'places', 4096, 'geom')
              FROM (SELECT CASE WHEN n > 1 THEN n END AS count,
                           CASE WHEN n = 1 THEN lower(osm_type) END AS type,
                           CASE WHEN n = 1 THEN osm_id END AS id,
                           CASE WHEN n = 1 THEN name END AS name,
                           ST_AsMVTGeom(ST_SetSRID(ST_MakePoint(px, py), 3857), b.env, 4096, 0, false) AS geom
                      FROM cells, bounds b) f
            """;

    private final JdbcClient jdbc;

    TileQuery(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The encoded tile; empty if there is no place in it. */
    byte[] tile(int z, int x, int y) {
        var statement = jdbc.sql(z < FIRST_UNCLUSTERED_ZOOM ? CLUSTERED : SINGLE)
                .param("z", z).param("x", x).param("y", y);
        if (z < FIRST_UNCLUSTERED_ZOOM) {
            statement = statement.param("cells", CELLS);
        }
        return statement.query((rs, row) -> rs.getBytes(1)).single();
    }
}
