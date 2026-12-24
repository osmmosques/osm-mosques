package org.osmmosques.importer.overpass;

import java.io.InputStream;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import org.osmmosques.model.OsmType;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Reads an Overpass JSON answer one element at a time. */
class OverpassResponseReader {

    // Elements are read one by one out of the document, so more tokens follow each of them.
    private final JsonMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();

    Instant read(InputStream body, Consumer<OsmElement> consumer) {
        Instant dataTime = null;
        boolean sawElements = false;
        try (JsonParser parser = mapper.createParser(body)) {
            if (parser.nextToken() != JsonToken.START_OBJECT) {
                throw new OverpassException("The answer is not a JSON object");
            }
            while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
                String field = parser.currentName();
                JsonToken value = parser.nextToken();
                switch (field) {
                    case "osm3s" -> {
                        JsonNode header = mapper.readTree(parser);
                        dataTime = Instant.parse(header.path("timestamp_osm_base").asString());
                    }
                    case "elements" -> {
                        if (value != JsonToken.START_ARRAY) {
                            throw new OverpassException("\"elements\" is not a list");
                        }
                        sawElements = true;
                        while (parser.nextToken() == JsonToken.START_OBJECT) {
                            consumer.accept(element(mapper.readTree(parser)));
                        }
                    }
                    // Timeouts and memory limits are reported here, after a partial result.
                    case "remark" -> throw new OverpassException("Overpass: " + parser.getString());
                    default -> parser.skipChildren();
                }
            }
        }
        if (dataTime == null || !sawElements) {
            throw new OverpassException("The answer lacks the data time or the elements");
        }
        return dataTime;
    }

    private static OsmElement element(JsonNode node) {
        JsonNode position = node.has("center") ? node.get("center") : node;
        Map<String, String> tags = new LinkedHashMap<>();
        node.path("tags").properties().forEach(tag -> tags.put(tag.getKey(), tag.getValue().asString()));
        return new OsmElement(
                OsmType.valueOf(node.get("type").asString().toUpperCase(java.util.Locale.ROOT)),
                node.get("id").asLong(),
                position.has("lat") ? position.get("lat").asDouble() : null,
                position.has("lon") ? position.get("lon").asDouble() : null,
                node.path("version").asInt(),
                Instant.parse(node.get("timestamp").asString()),
                tags);
    }
}
