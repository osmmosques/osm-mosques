package org.osmmosques.server.place;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
class PlaceQuery {

    private static final TypeReference<Map<String, String>> TAGS = new TypeReference<>() {
    };

    private final JdbcClient jdbc;
    private final JsonMapper json;

    PlaceQuery(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    /** A place that the map shows; hidden ones, duplicates for example, are not found. */
    Optional<PlaceDetails> shown(String type, long id) {
        return jdbc.sql("""
                        SELECT osm_type, osm_id, kind, name, ST_Y(geom) AS lat, ST_X(geom) AS lon, tags,
                               osm_version, osm_timestamp
                          FROM osm.place
                         WHERE osm_type = :type AND osm_id = :id AND visibility = 'SHOWN'
                        """)
                .param("type", type).param("id", id)
                .query((rs, row) -> PlaceDetails.of(rs.getString("osm_type"), rs.getLong("osm_id"),
                        rs.getString("kind"), rs.getString("name"), rs.getDouble("lat"), rs.getDouble("lon"),
                        json.readValue(rs.getString("tags"), TAGS), rs.getInt("osm_version"),
                        rs.getObject("osm_timestamp", OffsetDateTime.class)))
                .optional();
    }
}
