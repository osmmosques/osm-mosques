package org.osmmosques.importer.load;

import java.time.ZoneOffset;
import java.util.List;
import org.osmmosques.importer.overpass.BoundingBox;
import org.osmmosques.importer.overpass.OsmElement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Repository
class JdbcPlaceLoader implements PlaceLoader {

    private static final int DELETE_BATCH = 5000;

    private static final String UPSERT = """
            INSERT INTO osm.place (osm_type, osm_id, kind, visibility, name, geom, tags,
                                   osm_version, osm_timestamp, last_run_id)
            VALUES (?, ?, ?, ?, ?, ST_SetSRID(ST_MakePoint(?, ?), 4326), ?::jsonb, ?, ?, ?)
            ON CONFLICT (osm_type, osm_id) DO UPDATE SET
                kind = EXCLUDED.kind, visibility = EXCLUDED.visibility, name = EXCLUDED.name,
                geom = EXCLUDED.geom, tags = EXCLUDED.tags, osm_version = EXCLUDED.osm_version,
                osm_timestamp = EXCLUDED.osm_timestamp, last_run_id = EXCLUDED.last_run_id
            """;

    /*
     * A node and a way or relation within 15 m, with the same name or one of them unnamed. The
     * degree box is only there so that the index is used.
     */
    private static final String DUPLICATES = """
            WITH pair AS (
                SELECT n.osm_id AS node_id, n.name AS node_name, w.osm_type, w.osm_id
                  FROM osm.place n
                  JOIN osm.place w
                    ON w.visibility = 'SHOWN' AND w.osm_type <> 'NODE'
                   AND w.geom && ST_Expand(n.geom, 0.001)
                   AND ST_DWithin(w.geom::geography, n.geom::geography, 15)
                   AND (n.name IS NULL OR w.name IS NULL OR n.name = w.name)
                 WHERE n.visibility = 'SHOWN' AND n.osm_type = 'NODE'
            ), named AS (
                UPDATE osm.place p SET name = pair.node_name
                  FROM pair
                 WHERE p.osm_type = pair.osm_type AND p.osm_id = pair.osm_id
                   AND p.name IS NULL AND pair.node_name IS NOT NULL
            )
            UPDATE osm.place p SET visibility = 'DUPLICATE'
              FROM pair
             WHERE p.osm_type = 'NODE' AND p.osm_id = pair.node_id
            """;

    private final JdbcTemplate jdbc;
    private final JsonMapper mapper = JsonMapper.builder().build();

    JdbcPlaceLoader(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void upsert(long runId, List<Entry> batch) {
        jdbc.batchUpdate(UPSERT, batch, batch.size(), (statement, entry) -> {
            OsmElement element = entry.element();
            String name = element.tags().get("name");
            statement.setString(1, element.type().name());
            statement.setLong(2, element.id());
            statement.setString(3, entry.classification().kind().name());
            statement.setString(4, entry.classification().visibility().name());
            statement.setString(5, name == null || name.isBlank() ? null : name);
            statement.setDouble(6, element.lon());
            statement.setDouble(7, element.lat());
            statement.setString(8, mapper.writeValueAsString(element.tags()));
            statement.setInt(9, element.version());
            statement.setObject(10, element.timestamp().atOffset(ZoneOffset.UTC));
            statement.setLong(11, runId);
        });
    }

    @Override
    public void complete(long runId, BoundingBox area) {
        // Each statement commits on its own.
        String inArea = area == null ? "" : " AND geom && ST_MakeEnvelope(?, ?, ?, ?, 4326)";
        String delete = "DELETE FROM osm.place WHERE ctid IN (SELECT ctid FROM osm.place WHERE last_run_id <> ?"
                + inArea + " LIMIT " + DELETE_BATCH + ")";
        Object[] args = area == null ? new Object[] {runId}
                : new Object[] {runId, area.west(), area.south(), area.east(), area.north()};
        while (jdbc.update(delete, args) == DELETE_BATCH) {
            // next batch
        }
        jdbc.update(DUPLICATES);
    }
}
