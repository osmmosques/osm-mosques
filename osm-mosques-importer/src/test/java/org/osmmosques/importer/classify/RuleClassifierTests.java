package org.osmmosques.importer.classify;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.osmmosques.importer.overpass.OsmElement;
import org.osmmosques.model.OsmType;
import org.osmmosques.model.PlaceKind;
import org.osmmosques.model.Visibility;

class RuleClassifierTests {

    private final Classifier classifier = new RuleClassifier();

    private Optional<Classification> classify(String... keysAndValues) {
        Map<String, String> tags = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            tags.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return classifier.classify(new OsmElement(OsmType.NODE, 1, 0.0, 0.0, 1, Instant.EPOCH, tags));
    }

    private Optional<Classification> mosque(String... more) {
        String[] tags = new String[more.length + 4];
        System.arraycopy(new String[] {"amenity", "place_of_worship", "religion", "muslim"}, 0, tags, 0, 4);
        System.arraycopy(more, 0, tags, 4, more.length);
        return classify(tags);
    }

    private static Optional<Classification> is(PlaceKind kind, Visibility visibility) {
        return Optional.of(new Classification(kind, visibility));
    }

    @Test
    void muslimPlaceOfWorshipIsShown() {
        assertThat(mosque()).isEqualTo(is(PlaceKind.MOSQUE, Visibility.SHOWN));
        assertThat(mosque("place_of_worship", "musalla")).isEqualTo(is(PlaceKind.PRAYER_ROOM, Visibility.SHOWN));
        assertThat(mosque("place_of_worship", "shrine")).isEqualTo(is(PlaceKind.SHRINE, Visibility.SHOWN));
        assertThat(mosque("place_of_worship", "something")).isEqualTo(is(PlaceKind.MOSQUE, Visibility.SHOWN));
    }

    @Test
    void someAreStoredButNotShown() {
        assertThat(mosque("access", "private")).isEqualTo(is(PlaceKind.MOSQUE, Visibility.PRIVATE));
        assertThat(mosque("access", "yes")).isEqualTo(is(PlaceKind.MOSQUE, Visibility.SHOWN));
        assertThat(mosque("disused", "yes")).isEqualTo(is(PlaceKind.MOSQUE, Visibility.DISUSED));
        assertThat(classify("building", "mosque")).isEqualTo(is(PlaceKind.MOSQUE, Visibility.BUILDING_ONLY));
    }

    @Test
    void earlierUseDoesNotExclude() {
        assertThat(mosque("was:religion", "christian", "disused:shop", "bakery"))
                .isEqualTo(is(PlaceKind.MOSQUE, Visibility.SHOWN));
    }

    @Test
    void everythingElseIsNotStored() {
        assertThat(classify("amenity", "place_of_worship", "religion", "christian", "building", "mosque")).isEmpty();
        assertThat(classify("building", "mosque", "amenity", "community_centre")).isEmpty();
        assertThat(classify("building", "mosque", "religion", "christian")).isEmpty();
        assertThat(classify("name", "Mosque")).isEmpty();
    }
}
