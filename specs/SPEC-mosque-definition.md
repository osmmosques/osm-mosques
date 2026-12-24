# Which OSM objects are mosques

## Rules

| Object | Treatment |
|---|---|
| `amenity=place_of_worship` + `religion=muslim` | on the map |
| ... with `place_of_worship=musalla` | on the map, kind "prayer room" |
| ... with `place_of_worship=shrine`, `imamzadeh`, `husayniyyah`, `zawiyah`, `eidgah` | on the map, own kind |
| ... with `access=private` or `no`, `disused=yes`, `abandoned=yes` | stored, not shown |
| `building=mosque` without `amenity`, religion unset or muslim | stored, not shown (quality check) |
| anything else | not loaded |

- Any other `place_of_worship` value, or none, is kind "mosque".
- `was:*` and `disused:*` keys do not exclude an object whose current tags
  match: they usually describe an earlier use (for example `was:religion`).
- Do not guess the kind from the name. Names can feed quality checks later.
- Denomination is shown when present, never required.

## Duplicates

(First stage) A node and a way or relation within 15 m, with the same name or
one of them unnamed, are shown once: keep the way or relation, take a missing
name from the node. Exact matching by containment needs member geometry and can
follow later.

## Query

    [out:json][timeout:900][maxsize:1073741824];
    (
      nwr["amenity"="place_of_worship"]["religion"="muslim"];
      nwr["building"="mosque"];
    );
    out meta center qt;

- `out meta` gives version and timestamp, and also user name, user id and
  changeset. Those three are personal data: drop them on load, and do not keep
  raw responses longer than needed.
- Objects without a centre (broken relations) are skipped and counted.
- Apply `building=mosque` rules in the loader (religion, lifecycle keys).

## Data as of 2026-12-24

One worldwide Overpass request with a wider filter (all `religion=muslim`,
`building=mosque`, `amenity=mosque` and `amenity=prayer_room`): 361,750
objects, 174 MB, 52 s.

| Group | Objects |
|---|---|
| Matching the main pair | 296,885 (186k ways, 109k nodes, 1.1k relations) |
| - tagged musalla | 1,902 |
| - tagged shrine, imamzadeh, husayniyyah, zawiyah, eidgah | about 370 |
| - `access=private` or `no` | 60 |
| - named | 166,797 |
| `building=mosque`, no amenity, religion unset or muslim | 15,010 (8,251 within 100 m of a main object) |
| `religion=muslim` cemeteries | about 33,000 |
| `landuse=religious`, muslim, no amenity | 4,580 (3,342 within 100 m of a main object) |
| muslim, neither amenity nor landuse | 3,222 (302 named like a mosque) |
| `amenity=mosque` (not a documented tag) | 64 |
| `amenity=prayer_room` | 2 |

- Prayer rooms are under-tagged: about 14,700 main objects have a name such as
  musala, musholla or surau, only 1,632 of them are tagged musalla.
- Possible duplicates: about 6,800 node and way pairs within 15 m with the same
  or a missing name (2 %).
- About 6,800 `building=mosque` objects have no main object nearby. The wiki
  reads building alone as former or closed use; in practice many may be
  incompletely mapped mosques.

| Area (bounding box) | Objects | Named | With denomination | Ways |
|---|---|---|---|---|
| Indonesia | 83k | 62 % | 7 % | 74 % |
| Turkey | 51k | 48 % | 60 % | 93 % |
| Saudi Arabia | 23k | 43 % | 23 % | 47 % |
| Germany | 1.9k | 92 % | 25 % | 51 % |
| Britain | 1.4k | 96 % | 32 % | 76 % |

Boxes are rough and include parts of neighbouring countries.

Sources: [building=mosque](https://wiki.openstreetmap.org/wiki/Tag:building%3Dmosque),
[Mosque](https://wiki.openstreetmap.org/wiki/Mosque),
[Key:place_of_worship](https://wiki.openstreetmap.org/wiki/Key:place_of_worship).
