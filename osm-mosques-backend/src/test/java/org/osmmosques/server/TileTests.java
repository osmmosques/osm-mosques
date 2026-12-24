package org.osmmosques.server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TileTests {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer DB = new PostgreSQLContainer(
            DockerImageName.parse("postgis/postgis:18-3.7-alpine").asCompatibleSubstituteFor("postgres"));

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void threePlaces() {
        jdbc.sql("DELETE FROM osm.place").update();
        // Two neighbours in Munich, one hidden place beside them.
        insert(1, "SHOWN", "First", 11.5000, 48.1000);
        insert(2, "SHOWN", "Second", 11.5001, 48.1001);
        insert(3, "BUILDING_ONLY", "Hidden", 11.5002, 48.1002);
    }

    @Test
    void neighboursAreOneClusterWhenZoomedOut() throws Exception {
        assertThat(tile("/api/tiles/0/0/0.mvt")).contains("places", "count")
                .doesNotContain("First", "Second", "Hidden");
    }

    @Test
    void shownPlacesAreSinglePointsWhenZoomedIn() throws Exception {
        assertThat(tile("/api/tiles/10/544/355.mvt")).contains("First", "Second", "node")
                .doesNotContain("Hidden", "count");
    }

    @Test
    void emptyTileHasNoContent() throws Exception {
        mvc.perform(get("/api/tiles/10/0/0.mvt")).andExpect(status().isNoContent());
    }

    @Test
    void tilesOutsideTheGridAreRefused() throws Exception {
        for (var path : new String[] {"/api/tiles/0/1/0.mvt", "/api/tiles/15/0/0.mvt", "/api/tiles/2/0/-1.mvt"}) {
            mvc.perform(get(path)).andExpect(status().isBadRequest());
        }
    }

    private String tile(String path) throws Exception {
        var response = mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/vnd.mapbox-vector-tile"))
                .andReturn().getResponse();
        // Names and keys are stored as plain text in the encoded tile.
        return new String(response.getContentAsByteArray(), StandardCharsets.UTF_8);
    }

    private void insert(long id, String visibility, String name, double lon, double lat) {
        jdbc.sql("""
                        INSERT INTO osm.place (osm_type, osm_id, kind, visibility, name, geom, tags,
                                               osm_version, osm_timestamp, last_run_id)
                        VALUES ('NODE', :id, 'MOSQUE', :visibility, :name,
                                ST_SetSRID(ST_MakePoint(:lon, :lat), 4326), '{}', 1, now(), 1)
                        """)
                .param("id", id).param("visibility", visibility).param("name", name)
                .param("lon", lon).param("lat", lat)
                .update();
    }
}
