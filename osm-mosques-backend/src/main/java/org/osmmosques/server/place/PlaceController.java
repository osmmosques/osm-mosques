package org.osmmosques.server.place;

import java.time.Duration;
import java.util.Locale;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class PlaceController {

    private final PlaceQuery places;

    PlaceController(PlaceQuery places) {
        this.places = places;
    }

    @GetMapping("/api/places/{type}/{id}")
    ResponseEntity<PlaceDetails> place(@PathVariable String type, @PathVariable long id) {
        return places.shown(type.toUpperCase(Locale.ROOT), id)
                .map(place -> ResponseEntity.ok()
                        .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)))
                        .body(place))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "no such place"));
    }
}
