package org.osmmosques.importer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.osmmosques.importer.load.ImportRuns;
import org.osmmosques.importer.overpass.OsmElement;
import org.osmmosques.importer.overpass.OverpassClient;
import org.osmmosques.model.OsmType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Whole imports against a real database, with made-up answers from Overpass. */
@SpringBootTest(properties = {"importer.run-on-start=false", "importer.area=48,11,49,12",
        "spring.flyway.enabled=true"})
@Testcontainers
class ImportTests {

    private static final Map<String, String> MOSQUE = Map.of("amenity", "place_of_worship", "religion", "muslim");

    @Container
    @ServiceConnection
    static final PostgreSQLContainer DB = new PostgreSQLContainer(
            DockerImageName.parse("postgis/postgis:18-3.7-alpine").asCompatibleSubstituteFor("postgres"));

    @Autowired
    ImportJob job;

    @Autowired
    JdbcClient jdbc;

    @MockitoBean
    OverpassClient overpass;

    @BeforeEach
    void empty() {
        jdbc.sql("TRUNCATE osm.place, osm.import_run").update();
    }

    private static OsmElement element(OsmType type, long id, double lat, Map<String, String> tags) {
        return new OsmElement(type, id, lat, 11.5, 1, Instant.EPOCH, tags);
    }

    private static List<OsmElement> mosques(int count) {
        return java.util.stream.IntStream.rangeClosed(1, count)
                .mapToObj(i -> element(OsmType.NODE, i, 48 + i * 0.01, MOSQUE)).toList();
    }

    private void answer(List<OsmElement> elements) {
        doAnswer(call -> {
            Consumer<OsmElement> consumer = call.getArgument(1);
            elements.forEach(consumer);
            return Instant.EPOCH;
        }).when(overpass).fetch(any(), any());
    }

    private long places() {
        return jdbc.sql("SELECT count(*) FROM osm.place").query(Long.class).single();
    }

    @Test
    void nodeNextToItsBuildingIsADuplicateAndGivesItTheName() {
        var named = new java.util.HashMap<>(MOSQUE);
        named.put("name", "Mosque");
        answer(List.of(element(OsmType.WAY, 1, 48.1, MOSQUE), element(OsmType.NODE, 2, 48.10005, named),
                element(OsmType.NODE, 3, 48.2, MOSQUE)));

        assertThat(job.run()).isEqualTo(ImportRuns.Status.SUCCEEDED);

        assertThat(jdbc.sql("SELECT visibility FROM osm.place ORDER BY osm_id").query(String.class).list())
                .containsExactly("SHOWN", "DUPLICATE", "SHOWN");
        assertThat(jdbc.sql("SELECT name FROM osm.place WHERE osm_type = 'WAY'").query(String.class).single())
                .isEqualTo("Mosque");
    }

    @Test
    void unseenPlacesAreDeletedOnlyInsideTheArea() {
        answer(mosques(30));
        job.run();
        jdbc.sql("""
                INSERT INTO osm.place VALUES ('NODE', 999, 'MOSQUE', 'SHOWN', NULL,
                    ST_SetSRID(ST_MakePoint(29, 41), 4326), '{}', 1, now(), 0)
                """).update();

        answer(mosques(29));
        assertThat(job.run()).isEqualTo(ImportRuns.Status.SUCCEEDED);

        assertThat(places()).isEqualTo(30); // 29 seen, one elsewhere
    }

    @Test
    void muchSmallerAnswerDeletesNothing() {
        answer(mosques(30));
        job.run();

        answer(mosques(10));
        assertThat(job.run()).isEqualTo(ImportRuns.Status.REJECTED);

        assertThat(places()).isEqualTo(30);
    }
}
