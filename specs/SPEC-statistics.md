# Statistics

Draft.

- Totals and per country: shown places, by node, way and relation; a link
  that opens the map on the country. Continents by grouping countries.
- The country comes from the position, not from `addr:country` (1.5 %) and not
  from a geocoding service: country boundaries are loaded into PostGIS, and the
  importer sets the country of each place.
- Boundaries: Natural Earth (public domain) is enough for counting and is
  proposed; OSM boundaries are exact but far larger. Disputed areas need a
  decision.
- Counts are stored per import run, which gives a history over time.
