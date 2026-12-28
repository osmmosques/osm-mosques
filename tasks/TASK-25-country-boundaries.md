# Country boundaries

Spec: `../specs/SPEC-statistics.md`. Needed by the statistics
(`TASK-09-statistics.md`). Preferred: the boundaries OpenStreetMap uses.

The first implementation had no boundary shapes in the application: it took
the country from `addr:country` and from reverse geocoding. Its download
scripts cut extracts with Geofabrik's outline files.

Before implementing:

- [x] Look at how the first implementation did it
- [ ] Choose how to get the OSM boundaries: an Overpass query, a filtered planet
      file or a ready-made extract; compare size, load and terms
- [ ] Fall back to Natural Earth countries only if that proves too costly

Then:

- [ ] Download a version and keep the file, so that a load can be repeated
- [ ] Load it into a table of its own in PostGIS, outside the schema `osm`
- [ ] A job of its own, run by hand when new boundaries are wanted
- [ ] Credit OpenStreetMap for the boundaries (ODbL)
- [ ] Check places near coasts and borders for a missing or wrong country
