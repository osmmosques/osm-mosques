# Features of the first implementation

Read from the code of the first site (2014-2021): `antique-webapp` (the full
application) and `monolith` (a later, smaller rewrite). The scripts that fetched
the data were kept apart and are not covered.

"Worked" means the code is complete enough to have run; none of it was run
now.

| Feature | In the old code | Now | Suggestion |
|---|---|---|---|
| World map of places, clustered | worked (Leaflet, bbox requests, per-country markers when zoomed out) | done, vector tiles | - |
| Permalink to a view | worked | done | - |
| Import: world, changed-only, one tile per day; nodes and ways | worked | done, one full query, relations too | scheduling still open |
| Popup: name, address, country, type, key | worked | details panel, without country | TASK-07 |
| Edit links: JOSM remote control (also adding `addr:country`), OSM history, zoom in; iD button from zoom 16 | worked | done except adding `addr:country`; JOSM, history, iD | TASK-07 |
| Reload one place from the OSM API | worked, unauthenticated | missing | TASK-07 |
| Locate me, address search, context menu (coordinates, centre) | worked | locate me done; search missing | TASK-08 |
| Base layers: OSM, Esri streets and imagery, Watercolor, Thunderforest, Google | worked | four vector styles, no imagery | TASK-08 |
| Statistics: totals, per country and continent, nodes and ways, flags | worked (continents never filled) | missing | TASK-09 |
| Map of places without `addr:country`, in three colours by how the country is known | worked | missing | TASK-10 |
| Lists of all places as sortable tables | worked, unpaged | missing | drop: 290,000 rows |
| Countries and addresses by geocoding service (OpenCage), queued | worked | missing | replace by boundary polygons, TASK-09 |
| Notifications to Slack | worked | missing | failure notification with scheduled imports |
| Navigation: map, about, blog, contact, statistics, privacy, imprint | worked, mostly links to the blog | missing | TASK-12 |
| Translations German and Turkish | partly | English and German | TASK-12 |
| taginfo project file | published | missing | TASK-12 |
| API description (OpenAPI), health and management endpoints | monolith | health only | decide whether an API description is wanted |
| User preferences, sidebar | empty placeholders | - | drop until login |

## Ideas the old code only announced

The taginfo file names tags that no code read: cemeteries
(`landuse=cemetery`), minarets (`tower:type=minaret`), `image`,
`denomination`. Cemeteries were since decided in the mosque definition.

## Not to carry over

- Endpoints that change data without authentication.
- A session for every visitor without a need for it.
- Third-party scripts, tiles and flag images loaded by the browser.

## How often OSM has the data

290,033 shown places, 2026-12-24:

| Tag | Share |
|---|---|
| name | 57 % (`name:ar` 5 %, `name:en` 5 %) |
| denomination | 24 % |
| addr:city / street / postcode / country | 16 / 8 / 4 / 1.5 % |
| wikidata | 1.4 % |
| website, opening_hours, wheelchair, phone | under 1 % each |
