package org.osmmosques.importer.overpass;

import java.time.Instant;
import java.util.Map;
import org.osmmosques.model.OsmType;

/** One element of an Overpass answer. Editor name, user id and changeset are deliberately absent. */
public record OsmElement(OsmType type, long id, Double lat, Double lon, int version, Instant timestamp,
        Map<String, String> tags) {
}
