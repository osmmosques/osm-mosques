package org.osmmosques.importer.overpass;

import java.time.Instant;
import java.util.function.Consumer;

/** Runs the mosque query and streams the answer, which is too large to hold as one document. */
public interface OverpassClient {

    /**
     * @param area limits the query, or {@code null} for the whole world
     * @return the time of the OSM data that was served
     * @throws OverpassException if the answer is not complete
     */
    Instant fetch(BoundingBox area, Consumer<OsmElement> consumer);
}
