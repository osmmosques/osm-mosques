# Statistics

Draft.

- Totals and per country: shown places, by node, way and relation; a link
  that opens the map on the country. Continents by grouping countries.
- The country comes from the position, not from `addr:country` (1.5 %) and not
  from a geocoding service: country boundaries are loaded into PostGIS, and the
  importer sets the country of each place.
- Boundaries: those of OpenStreetMap (country relations, `admin_level=2`) are
  preferred, so that the statistics follow the same source as the places.
  Natural Earth is the fallback if they prove too costly to get or to load.
- The boundaries are downloaded and loaded by a job of their own, apart from
  the import of places: they rarely change.
- Borders follow the source (`SPEC-overview.md`); there is nothing of our own to
  decide about disputed areas.
- Counts are stored per import run, which gives a history over time.
