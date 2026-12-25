package org.osmmosques.server.place;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

/** One place as the details view shows it. What OSM does not record is left out. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
record PlaceDetails(String type, long id, String kind, String name, Map<String, String> names, double lat, double lon,
        Address address, String denomination, String website, String phone, String openingHours, String wheelchair,
        int osmVersion, OffsetDateTime osmTimestamp) {

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    record Address(String street, String housenumber, String postcode, String city, String country) {
    }

    /** Translations are tagged {@code name:} and a language code; other suffixes mean something else. */
    private static final Pattern TRANSLATED_NAME = Pattern.compile("name:([a-z]{2,3}(-[A-Z][a-z]{3})?)");

    static PlaceDetails of(String type, long id, String kind, String name, double lat, double lon,
            Map<String, String> tags, int osmVersion, OffsetDateTime osmTimestamp) {
        var names = new TreeMap<String, String>();
        tags.forEach((key, value) -> {
            var match = TRANSLATED_NAME.matcher(key);
            if (match.matches()) {
                names.put(match.group(1), value);
            }
        });
        var address = new Address(tags.get("addr:street"), tags.get("addr:housenumber"), tags.get("addr:postcode"),
                tags.get("addr:city"), tags.get("addr:country"));
        boolean anyAddress = address.street() != null || address.city() != null || address.postcode() != null
                || address.country() != null;
        return new PlaceDetails(type.toLowerCase(Locale.ROOT), id, kind.toLowerCase(Locale.ROOT), name, names, lat, lon,
                anyAddress ? address : null, tags.get("denomination"), webAddress(tags),
                first(tags, "phone", "contact:phone"), tags.get("opening_hours"), tags.get("wheelchair"),
                osmVersion, osmTimestamp);
    }

    /** Only what a browser opens as a web page: the value is whatever somebody typed. */
    private static String webAddress(Map<String, String> tags) {
        String value = first(tags, "website", "contact:website");
        if (value == null) {
            return null;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return value;
        }
        // "www.example.org" is common; anything with another scheme is dropped.
        return lower.startsWith("www.") ? "https://" + value : null;
    }

    private static String first(Map<String, String> tags, String key, String otherKey) {
        return tags.getOrDefault(key, tags.get(otherKey));
    }
}
