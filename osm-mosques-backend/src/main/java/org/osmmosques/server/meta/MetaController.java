package org.osmmosques.server.meta;

import java.time.OffsetDateTime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** How many places the map shows and how old the data is. */
@RestController
class MetaController {

    record Meta(long places, OffsetDateTime dataTimestamp) {
    }

    private final JdbcClient jdbc;

    MetaController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/meta")
    Meta meta() {
        return jdbc.sql("""
                        SELECT (SELECT count(*) FROM osm.place WHERE visibility = 'SHOWN') AS places,
                               (SELECT max(data_timestamp) FROM osm.import_run
                                 WHERE status = 'SUCCEEDED') AS data_timestamp
                        """)
                .query((rs, row) -> new Meta(rs.getLong("places"),
                        rs.getObject("data_timestamp", OffsetDateTime.class)))
                .single();
    }
}
