package org.osmmosques.importer.classify;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.osmmosques.importer.overpass.OsmElement;
import org.osmmosques.model.PlaceKind;
import org.osmmosques.model.Visibility;
import org.springframework.stereotype.Component;

/** The rules of {@code specs/SPEC-mosque-definition.md}. */
@Component
class RuleClassifier implements Classifier {

    private static final Set<String> PRIVATE = Set.of("private", "no");

    @Override
    public Optional<Classification> classify(OsmElement element) {
        Map<String, String> tags = element.tags();
        String religion = tags.get("religion");
        if ("place_of_worship".equals(tags.get("amenity")) && "muslim".equals(religion)) {
            return Optional.of(new Classification(kind(tags), visibility(tags)));
        }
        if ("mosque".equals(tags.get("building")) && !tags.containsKey("amenity")
                && (religion == null || "muslim".equals(religion))) {
            return Optional.of(new Classification(kind(tags), Visibility.BUILDING_ONLY));
        }
        return Optional.empty();
    }

    private static PlaceKind kind(Map<String, String> tags) {
        return switch (tags.getOrDefault("place_of_worship", "")) {
            case "musalla" -> PlaceKind.PRAYER_ROOM;
            case "shrine" -> PlaceKind.SHRINE;
            case "imamzadeh" -> PlaceKind.IMAMZADEH;
            case "husayniyyah" -> PlaceKind.HUSAYNIYYAH;
            case "zawiyah" -> PlaceKind.ZAWIYAH;
            case "eidgah" -> PlaceKind.EIDGAH;
            default -> PlaceKind.MOSQUE;
        };
    }

    private static Visibility visibility(Map<String, String> tags) {
        if ("yes".equals(tags.get("disused")) || "yes".equals(tags.get("abandoned"))) {
            return Visibility.DISUSED;
        }
        String access = tags.get("access");
        return access != null && PRIVATE.contains(access) ? Visibility.PRIVATE : Visibility.SHOWN;
    }
}
