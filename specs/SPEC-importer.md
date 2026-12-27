# Importer

A command line job: it runs, loads and exits. The
scheduler is outside the application.

## Steps

1. Record a run as `RUNNING`.
2. `overpass`: one query for the whole world, or for one bounding box,
   returning tags and a centre per element. The answer is large, so it is read as a stream.
3. `classify`: decide per element whether it is stored, its kind and its
   visibility (`SPEC-mosque-definition.md`). Plain code without database or
   network, so the definition is tested directly.
4. `load`: upsert into `osm.place` in batches, each in its own transaction, and
   mark every row with the run.
5. Once the whole answer is loaded: if it is plausible, delete the places the
   run did not see (in batches) and mark duplicates. With a bounding box,
   nothing outside it is deleted.

There is no transaction around the whole import. While a run is in progress the
map may show a mix of old and new data.

A run that fails, or that returns implausibly little (by default more than 5 %
fewer places than the last successful one of the same area), deletes nothing and ends as
`FAILED` or `REJECTED`. What it already wrote stays; the next successful run
puts it right.

## Kept downloads

With `IMPORT_DOWNLOAD_DIR` set, each complete answer is kept there, one file
per area, compressed. It is written from the elements as read, so it has no
editor names. A file replaces the older one only once the answer is complete.
While it is younger than `IMPORT_REUSE_MAX_AGE` (default 0: never), an import
loads it instead of asking Overpass, and records the data time of the file.

## Modules

`overpass`, `classify` (uses `overpass`) and `load` (uses both), under
`org.osmmosques.importer`.

## Why Java

It shares the build, the types and the database code with the backend.

## Settings

`DB_URL`, `DB_USER`, `DB_PASSWORD`, `OVERPASS_URL`, `IMPORT_AREA`
(`south,west,north,east`; empty for the world), `IMPORT_DOWNLOAD_DIR` and
`IMPORT_REUSE_MAX_AGE`. The User-Agent names the
project.

## State

Implemented and tried on one city region and on the whole world. A busy
server is asked again with growing pauses; a query that is cut off is not
repeated. The query for the world may run for 15 minutes: on a busy server
five were not enough. Nothing prevents two imports from running at once.
