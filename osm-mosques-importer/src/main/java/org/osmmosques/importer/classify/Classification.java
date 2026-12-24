package org.osmmosques.importer.classify;

import org.osmmosques.model.PlaceKind;
import org.osmmosques.model.Visibility;

public record Classification(PlaceKind kind, Visibility visibility) {
}
