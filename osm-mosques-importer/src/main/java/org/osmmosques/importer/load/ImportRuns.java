package org.osmmosques.importer.load;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.OptionalInt;
import org.osmmosques.importer.overpass.BoundingBox;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The log of imports in {@code osm.import_run}. */
@Repository
public class ImportRuns {

    public enum Status { RUNNING, SUCCEEDED, REJECTED, FAILED }

    private final JdbcClient jdbc;

    ImportRuns(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long start(BoundingBox area) {
        return jdbc.sql("""
                INSERT INTO osm.import_run (started_at, status, area) VALUES (now(), 'RUNNING', ?)
                RETURNING id
                """).param(text(area)).query(Long.class).single();
    }

    public void finish(long id, Status status, Instant dataTime, Integer places, String message) {
        OffsetDateTime data = dataTime == null ? null : dataTime.atOffset(ZoneOffset.UTC);
        jdbc.sql("""
                UPDATE osm.import_run
                   SET finished_at = now(), status = ?, data_timestamp = ?, places = ?, message = ?
                 WHERE id = ?
                """).params(status.name(), data, places, message, id).update();
    }

    /** @return the size of the last successful import of the same area */
    public OptionalInt lastSucceededPlaces(BoundingBox area) {
        return jdbc.sql("""
                SELECT places FROM osm.import_run
                 WHERE status = 'SUCCEEDED' AND area IS NOT DISTINCT FROM ?
                 ORDER BY id DESC LIMIT 1
                """).param(text(area)).query(Integer.class).optional()
                .map(OptionalInt::of).orElseGet(OptionalInt::empty);
    }

    private static String text(BoundingBox area) {
        return area == null ? null : area.toString();
    }
}
