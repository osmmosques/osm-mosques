# Overview

osm-mosques shows the mosques of the world, as recorded in OpenStreetMap
(OSM), on a public map.

## Principles

- OSM is the source of truth. The application keeps its own database, derived
  from OSM data, so that serving the map needs no OSM API requests.
- Worldwide scope.
- Viewing the map needs no account.
- Visitor privacy comes first: as little data and as few third-party requests
  as possible.

## Building blocks

- Importer: fetches OSM data through the Overpass API and loads the database.
- Database: PostgreSQL with PostGIS.
- Backend: Java and Spring Boot.
- Web frontend: Next.js with an interactive map. It is built in containers;
  no host needs Node.
- Deployment: containers with Compose.

## Stages

1. Public map from OSM data.
2. Improving data: links into OSM editors.
3. Login with an OSM account and editing on the site.
4. Further enhancements, such as external directories and machine interfaces.
