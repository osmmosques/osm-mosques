package org.osmmosques.server;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class PlaceTests {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer DB = new PostgreSQLContainer(
            DockerImageName.parse("postgis/postgis:18-3.7-alpine").asCompatibleSubstituteFor("postgres"));

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void places() {
        jdbc.sql("DELETE FROM osm.place").update();
        insert(1, "SHOWN", "First", """
                {"name": "First", "name:ar": "الأول", "name:etymology": "x", "addr:street": "Main Street",
                 "addr:housenumber": "1", "contact:website": "www.example.org", "phone": "+1 2"}""");
        insert(2, "SHOWN", null, """
                {"website": "javascript:alert(1)"}""");
        insert(3, "DUPLICATE", "Hidden", "{}");
    }

    @Test
    void showsWhatIsRecorded() throws Exception {
        mvc.perform(get("/api/places/node/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("First"))
                .andExpect(jsonPath("$.kind").value("mosque"))
                .andExpect(jsonPath("$.lat").value(48.1))
                .andExpect(jsonPath("$.names.ar").value("الأول"))
                .andExpect(jsonPath("$.names.etymology").doesNotExist())
                .andExpect(jsonPath("$.address.street").value("Main Street"))
                .andExpect(jsonPath("$.website").value("https://www.example.org"))
                .andExpect(jsonPath("$.phone").value("+1 2"));
    }

    @Test
    void leavesOutWhatIsUnknownOrUnsafe() throws Exception {
        mvc.perform(get("/api/places/node/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").doesNotExist())
                .andExpect(jsonPath("$.names").doesNotExist())
                .andExpect(jsonPath("$.address").doesNotExist())
                .andExpect(jsonPath("$.website").doesNotExist());
    }

    @Test
    void doesNotFindHiddenOrUnknownPlaces() throws Exception {
        for (var path : new String[] {"/api/places/node/3", "/api/places/way/1", "/api/places/thing/1"}) {
            mvc.perform(get(path)).andExpect(status().isNotFound());
        }
    }

    private void insert(long id, String visibility, String name, String tags) {
        jdbc.sql("""
                        INSERT INTO osm.place (osm_type, osm_id, kind, visibility, name, geom, tags,
                                               osm_version, osm_timestamp, last_run_id)
                        VALUES ('NODE', :id, 'MOSQUE', :visibility, :name,
                                ST_SetSRID(ST_MakePoint(11.5, 48.1), 4326), :tags::jsonb, 1, now(), 1)
                        """)
                .param("id", id).param("visibility", visibility).param("name", name).param("tags", tags)
                .update();
    }
}
