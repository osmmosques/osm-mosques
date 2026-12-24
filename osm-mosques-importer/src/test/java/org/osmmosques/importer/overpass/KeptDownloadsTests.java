package org.osmmosques.importer.overpass;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.osmmosques.model.OsmType;

class KeptDownloadsTests {

    private static final Instant DATA_TIME = Instant.parse("2026-01-02T03:04:05Z");

    private static final OsmElement NODE = new OsmElement(OsmType.NODE, 1, 48.1, 11.5, 3,
            Instant.parse("2025-01-01T00:00:00Z"), Map.of("name", "مسجد"));
    private static final OsmElement WITHOUT_POSITION = new OsmElement(OsmType.RELATION, 2, null, null, 1,
            Instant.parse("2025-01-01T00:00:00Z"), Map.of());

    @TempDir
    Path directory;

    private int downloads;

    private final OverpassClient source = (area, consumer) -> {
        downloads++;
        consumer.accept(NODE);
        consumer.accept(WITHOUT_POSITION);
        return DATA_TIME;
    };

    private List<OsmElement> fetch(OverpassClient from, Duration maxAge) {
        var elements = new ArrayList<OsmElement>();
        assertThat(new KeptDownloads(from, directory, maxAge).fetch(null, elements::add)).isEqualTo(DATA_TIME);
        return elements;
    }

    @Test
    void aKeptDownloadAnswersTheNextImport() {
        assertThat(fetch(source, Duration.ofDays(1))).containsExactly(NODE, WITHOUT_POSITION);
        assertThat(fetch(source, Duration.ofDays(1))).containsExactly(NODE, WITHOUT_POSITION);
        assertThat(downloads).isEqualTo(1);
    }

    @Test
    void anOldOneIsReplaced() {
        fetch(source, Duration.ZERO);
        fetch(source, Duration.ZERO);
        assertThat(downloads).isEqualTo(2);
    }

    @Test
    void aFailedDownloadLeavesTheKeptOne() throws Exception {
        fetch(source, Duration.ZERO);
        Path file = directory.resolve("world.json.gz");
        byte[] kept = Files.readAllBytes(file);
        OverpassClient cutOff = (area, consumer) -> {
            consumer.accept(NODE);
            throw new OverpassException("cut off");
        };

        assertThatThrownBy(() -> fetch(cutOff, Duration.ZERO)).isInstanceOf(OverpassException.class);

        assertThat(file).hasBinaryContent(kept);
        try (var files = Files.list(directory)) {
            assertThat(files).containsExactly(file);
        }
    }

    @Test
    void eachAreaHasItsOwnFile() {
        assertThat(KeptDownloads.fileName(BoundingBox.parse("47.9,11.1,48.4,11.9")))
                .isEqualTo("47.9_11.1_48.4_11.9.json.gz");
    }
}
