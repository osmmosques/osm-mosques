# Importer

A command line job: it runs, loads and exits. The
scheduler is outside the application.

## Steps

1. Record a run as `RUNNING`.
2. `overpass`: one query for the whole world, returning tags and a centre per
   element. The answer is large, so it is read as a stream.
3. `classify`: decide per element whether it is stored, its kind and its
   visibility (`SPEC-mosque-definition.md`). Plain code without database or
   network, so the definition is tested directly.
4. `load`: upsert into `osm.place` in batches, each in its own transaction, and
   mark every row with the run.
5. Once the whole answer is loaded: if it is plausible, delete the places the
   run did not see and mark duplicates, also in batches.

There is no transaction around the whole import. While a run is in progress the
map may show a mix of old and new data.

A run that fails, or that returns implausibly little (proposal: more than 5 %
fewer places than the last successful one), deletes nothing and ends as
`FAILED` or `REJECTED`. What it already wrote stays; the next successful run
puts it right.

## Modules

`overpass`, `classify` (uses `overpass`) and `load` (uses both), under
`org.osmmosques.importer`.

## Why Java

It shares the build, the types and the database code with the backend.

## Settings

`DB_URL`, `DB_USER`, `DB_PASSWORD`, `OVERPASS_URL`. The User-Agent names the
project.

## State

Interfaces only: `OverpassClient`, `Classifier`, `PlaceLoader`. There is no
runner yet, so the job starts and exits without doing anything.
