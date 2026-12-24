package org.osmmosques.importer.overpass;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class OverpassResponseReaderTests {

    private static final String ANSWER = """
            {"version": 0.6, "generator": "Overpass API",
             "osm3s": {"timestamp_osm_base": "2026-01-02T03:04:05Z", "copyright": "ODbL"},
             "elements": [
               {"type": "node", "id": 1, "lat": 48.1, "lon": 11.3, "timestamp": "2025-01-01T00:00:00Z",
                "version": 2, "user": "someone", "uid": 5, "changeset": 6, "tags": {"name": "A"}},
               {"type": "way", "id": 2, "center": {"lat": 48.2, "lon": 11.4},
                "timestamp": "2025-01-01T00:00:00Z", "version": 1, "nodes": [1, 2]},
               {"type": "relation", "id": 3, "timestamp": "2025-01-01T00:00:00Z", "version": 1,
                "members": [{"type": "way", "ref": 2}]}
             ]%s}
            """;

    private static Instant read(String json, List<OsmElement> into) {
        return new OverpassResponseReader()
                .read(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), into::add);
    }

    @Test
    void readsPositionsTagsAndDataTime() {
        var elements = new ArrayList<OsmElement>();

        assertThat(read(ANSWER.formatted(""), elements)).isEqualTo(Instant.parse("2026-01-02T03:04:05Z"));

        assertThat(elements).hasSize(3);
        assertThat(elements.get(0).tags()).containsOnly(java.util.Map.entry("name", "A"));
        assertThat(elements.get(1).lat()).isEqualTo(48.2);
        assertThat(elements.get(2).lat()).isNull();
    }

    @Test
    void partialAnswerFails() {
        String withRemark = ANSWER.formatted(", \"remark\": \"runtime error: Query timed out\"");

        assertThatThrownBy(() -> read(withRemark, new ArrayList<>()))
                .isInstanceOf(OverpassException.class).hasMessageContaining("timed out");
    }

    @Test
    void queryCanBeLimitedToAnArea() {
        assertThat(HttpOverpassClient.query(null)).doesNotContain("bbox");
        assertThat(HttpOverpassClient.query(BoundingBox.parse("47.9,11.1,48.4,11.9")))
                .contains("[bbox:47.9,11.1,48.4,11.9];");
    }
}
