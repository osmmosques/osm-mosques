package org.osmmosques.importer.overpass;

import java.time.Instant;
import java.util.function.Consumer;

/** Runs the mosque query and streams the answer, which is too large to hold as one document. */
public interface OverpassClient {

    /** @return the time of the OSM data that was served */
    Instant fetch(Consumer<OsmElement> consumer);
}
