package org.osmmosques.importer.overpass;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.json.JsonMapper;

/**
 * Keeps each complete download, one file per area, and answers from it while it is young enough.
 * The file is written from the elements as they were read, so it has no editor names.
 */
@Component
class KeptDownloads implements OverpassClient {

    private static final Logger LOG = LoggerFactory.getLogger(KeptDownloads.class);

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final OverpassClient source;
    private final Path directory;
    private final Duration maxAge;

    @Autowired
    KeptDownloads(HttpOverpassClient overpass, @Value("${importer.download-dir}") String directory,
            @Value("${importer.reuse-max-age}") Duration maxAge) {
        this(overpass::fetch, directory.isBlank() ? null : Path.of(directory), maxAge);
    }

    /** @param directory where downloads are kept, or {@code null} to keep none */
    KeptDownloads(OverpassClient source, Path directory, Duration maxAge) {
        this.source = source;
        this.directory = directory;
        this.maxAge = maxAge;
    }

    @Override
    public Instant fetch(BoundingBox area, Consumer<OsmElement> consumer) {
        if (directory == null) {
            return source.fetch(area, consumer);
        }
        Path file = directory.resolve(fileName(area));
        try {
            Duration age = age(file);
            if (age != null && age.compareTo(maxAge) < 0) {
                LOG.info("Using the download kept in {}, {} hours old", file, age.toHours());
                try (InputStream in = new GZIPInputStream(Files.newInputStream(file))) {
                    return new OverpassResponseReader().read(in, consumer);
                }
            }
            return download(area, file, consumer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String fileName(BoundingBox area) {
        return (area == null ? "world" : area.toString().replace(',', '_')) + ".json.gz";
    }

    private static Duration age(Path file) throws IOException {
        try {
            return Duration.between(Files.getLastModifiedTime(file).toInstant(), Instant.now());
        } catch (NoSuchFileException e) {
            return null;
        }
    }

    /** The file is replaced only once the whole answer has arrived. */
    private Instant download(BoundingBox area, Path file, Consumer<OsmElement> consumer) throws IOException {
        Files.createDirectories(directory);
        Path partial = directory.resolve(file.getFileName() + ".partial");
        try {
            Instant dataTime;
            try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(partial));
                    JsonGenerator json = mapper.createGenerator(out)) {
                json.writeStartObject();
                json.writeArrayPropertyStart("elements");
                dataTime = source.fetch(area, element -> {
                    write(json, element);
                    consumer.accept(element);
                });
                json.writeEndArray();
                json.writeObjectPropertyStart("osm3s");
                json.writeStringProperty("timestamp_osm_base", dataTime.toString());
                json.writeEndObject();
                json.writeEndObject();
            }
            Files.move(partial, file, StandardCopyOption.ATOMIC_MOVE);
            LOG.info("Download kept in {}", file);
            return dataTime;
        } finally {
            Files.deleteIfExists(partial);
        }
    }

    private static void write(JsonGenerator json, OsmElement element) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("type", element.type().name().toLowerCase(java.util.Locale.ROOT));
        fields.put("id", element.id());
        if (element.lat() != null && element.lon() != null) {
            fields.put("lat", element.lat());
            fields.put("lon", element.lon());
        }
        fields.put("version", element.version());
        fields.put("timestamp", element.timestamp().toString());
        fields.put("tags", element.tags());
        json.writePOJO(fields);
    }
}
