package org.osmmosques.importer.overpass;

/** The query failed, or the answer cannot be trusted to be complete. */
public class OverpassException extends RuntimeException {

    public OverpassException(String message) {
        super(message);
    }
}
