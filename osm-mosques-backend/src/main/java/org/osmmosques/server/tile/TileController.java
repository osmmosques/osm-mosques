package org.osmmosques.server.tile;

import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class TileController {

    /** The map scales these tiles up when it is zoomed in further. */
    static final int MAX_ZOOM = 14;

    private static final String MVT = "application/vnd.mapbox-vector-tile";

    private final TileQuery tiles;

    TileController(TileQuery tiles) {
        this.tiles = tiles;
    }

    @GetMapping(path = "/api/tiles/{z}/{x}/{y}.mvt", produces = MVT)
    ResponseEntity<byte[]> tile(@PathVariable int z, @PathVariable int x, @PathVariable int y) {
        if (z < 0 || z > MAX_ZOOM || x < 0 || x >= 1 << z || y < 0 || y >= 1 << z) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "no such tile");
        }
        byte[] tile = tiles.tile(z, x, y);
        var cache = CacheControl.maxAge(Duration.ofMinutes(5));
        if (tile.length == 0) {
            return ResponseEntity.noContent().cacheControl(cache).build();
        }
        return ResponseEntity.ok().cacheControl(cache).body(tile);
    }
}
