package org.osmmosques.importer.load;

import java.util.List;
import org.osmmosques.importer.classify.Classification;
import org.osmmosques.importer.overpass.OsmElement;

/**
 * Writes one import into {@code osm.place} in batches. There is no transaction around the whole
 * import: places are removed only after a run has delivered everything and passed the check.
 */
public interface PlaceLoader {

    record Entry(OsmElement element, Classification classification) {
    }

    /** Upserts one batch in its own transaction and marks the rows with the run. */
    void upsert(long runId, List<Entry> batch);

    /** Deletes what the run did not see and marks duplicates. */
    void complete(long runId);
}
