# Frontend

Next.js, TypeScript, MapLibre GL.

| Path | Content |
|---|---|
| `app/` | pages and layout; the map is the start page |
| `components/` | `MosqueMap`, later the details panel |
| `lib/api.ts` | the only place that knows the backend's URLs |
| `messages/` | every visible text, one file per language |

- The browser talks to its own origin (`/api`) and to the basemap provider,
  nobody else. No external fonts, scripts or analytics.
- Basemap: OpenFreeMap. It is one constant, to be made configurable.
- English first. Direction and language are set on the page, and styles use
  logical properties, so that Arabic works later.

## State

The page shows the basemap only; places are not drawn yet.

## Build and development

Node runs only in a container (`docker-node.sh`, image in `pom.xml`):

    ./docker-node.sh npm install <package>
    PUBLISH_PORT=3000 BACKEND_URL=http://<backend>:8080 ./docker-node.sh npm run dev

`BACKEND_URL` makes the development server pass `/api` on. It must be an
address that the container can reach.
