# Frontend

Next.js, TypeScript, MapLibre GL.

| Path | Content |
|---|---|
| `app/` | pages and layout; the map is the start page |
| `components/` | the map, its place layers, the data status, the details panel |
| `lib/api.ts` | the only place that knows the backend's URLs |
| `messages/` | every visible text, one file per language (`SPEC-translations.md`) |
| `scripts/` | build steps |

- The browser talks to its own origin (`/api`) and to the basemap provider,
  nobody else. No external fonts, scripts or analytics.
- Basemap: OpenFreeMap, in the styles Liberty (default), Positron, Dark and
  Fiord, chosen on the map. `?map=` of a link wins over the choice kept in the
  browser. Which styles to offer is decided again before launch.
- Direction and language are set on the page, and styles use logical
  properties, so that Arabic works later.

## The map

- Places come from the backend's vector tiles: clusters with their count, then
  single points. A click on a cluster zooms in; a click on a place opens its
  details (`SPEC-place-details.md`).
- Over the map: title, language selector, number of places, date of the data.
- The basemap selector sits with the other controls at the top right: the
  unfolded attribution covers the bottom corners of a phone.
- Attribution stays short. On a narrow screen it folds into a button after five
  seconds, on dragging the map and when details open.
- A button moves the map to the user's position. The position is not sent to the
  application; the map tiles requested show the area.
- Position and zoom are in the address, so a view can be shared.
- Names from OSM are inserted as text, never as HTML.
- MapLibre's worker is a separate module. The build copies it into `public/`
  under its version; without it no map is drawn.

## Search and imagery (planned)

- Mosques by name are searched in our own database.
- Towns and addresses are searched with Photon, asked by our backend, so that
  the geocoder does not see who searches. It does get the search text, which
  the privacy notice says.
- A search starts when the visitor presses Enter, not while typing. The backend
  caches answers and limits requests.
- The geocoder's address is a setting. komoot's public instance
  (`photon.komoot.io`: worldwide, no key, fair use, no guarantee) serves as long
  as the load stays small; after that we host our own. A worldwide one needs
  about 95 GB of disk and twice that while updating, and the ready-made
  databases know only English, German, French and local names (2026-12-27).
  The public Nominatim server is not used.
- No aerial imagery until a source has terms that allow it and detail enough to
  show buildings.
- Street-level imagery: a link from a place to Mapillary, nothing embedded.

## Build and development

Node runs only in a container (`docker-node.sh`, image in `pom.xml`):

    ./docker-node.sh npm install <package>
    PUBLISH_PORT=3000 BACKEND_URL=http://<backend>:8080 ./docker-node.sh npm run dev

`BACKEND_URL` makes the development server pass `/api` on. It must be an
address that the container can reach.
