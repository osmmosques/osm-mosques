# Database

PostgreSQL with PostGIS.

## Schema

Data derived from OSM is in the schema `osm`, so that it can be thrown away
and loaded again. Data of our own (later: users, notes) gets its own schema
and refers to places by OSM type and id, without a foreign key that a reload
would break.

| Table | Content |
|---|---|
| `osm.place` | one row per stored place: key `(osm_type, osm_id)`, kind, visibility, name, point, all tags, OSM version and time, last run that saw it |
| `osm.import_run` | one row per import: area, times, status, data time, count, message |

- `tags` keeps every OSM tag (`jsonb`), so a new detail or language needs no
  new import logic and no migration. `name` is a column because every view
  uses it.
- Places that are not shown are stored too, with the reason in `visibility`.
- Ways and relations are stored as their centre point.
- No editor names or user ids.

## Migrations

Flyway, in `osm-mosques-database`. The backend applies them at start; the
importer expects a migrated database.
