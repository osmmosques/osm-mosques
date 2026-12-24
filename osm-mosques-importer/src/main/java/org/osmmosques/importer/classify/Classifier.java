package org.osmmosques.importer.classify;

import java.util.Optional;
import org.osmmosques.importer.overpass.OsmElement;

/** The mosque definition as code, without side effects. */
public interface Classifier {

    /** @return empty if the element is not to be stored */
    Optional<Classification> classify(OsmElement element);
}
