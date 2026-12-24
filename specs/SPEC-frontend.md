# Frontend

Next.js, TypeScript, MapLibre GL.

| Path | Content |
|---|---|
| `app/` | pages and layout; the map is the start page |
| `components/` | the map, its place layers, the data status; later the details panel |
| `lib/api.ts` | the only place that knows the backend's URLs |
| `messages/` | every visible text, one file per language |
| `scripts/` | build steps |

- The browser talks to its own origin (`/api`) and to the basemap provider,
  nobody else. No external fonts, scripts or analytics.
- Basemap: OpenFreeMap. It is one constant, to be made configurable.
- English first. Direction and language are set on the page, and styles use
  logical properties, so that Arabic works later.

## The map

- Places come from the backend's vector tiles: clusters with their count, then
  single points. A click on a cluster zooms in; a click on a place shows its
  name and a link to OpenStreetMap.
- Over the map: title, number of places, date of the data.
- Position and zoom are in the address, so a view can be shared.
- Names from OSM are inserted as text, never as HTML.
- MapLibre's worker is a separate module. The build copies it into `public/`
  under its version; without it no map is drawn.

The details panel is not built yet.

## Build and development

Node runs only in a container (`docker-node.sh`, image in `pom.xml`):

    ./docker-node.sh npm install <package>
    PUBLISH_PORT=3000 BACKEND_URL=http://<backend>:8080 ./docker-node.sh npm run dev

`BACKEND_URL` makes the development server pass `/api` on. It must be an
address that the container can reach.
