CREATE EXTENSION IF NOT EXISTS postgis;

-- Data derived from OSM. Data of our own gets its own schema later.
CREATE SCHEMA osm;

CREATE TABLE osm.place (
    osm_type       text        NOT NULL CHECK (osm_type IN ('NODE', 'WAY', 'RELATION')),
    osm_id         bigint      NOT NULL,
    kind           text        NOT NULL,
    visibility     text        NOT NULL,
    name           text,
    geom           geometry(Point, 4326) NOT NULL,
    tags           jsonb       NOT NULL,
    osm_version    integer     NOT NULL,
    osm_timestamp  timestamptz NOT NULL,
    last_run_id    bigint      NOT NULL,
    PRIMARY KEY (osm_type, osm_id)
);

CREATE INDEX place_geom_shown ON osm.place USING gist (geom) WHERE visibility = 'SHOWN';

CREATE TABLE osm.import_run (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    started_at      timestamptz NOT NULL,
    finished_at     timestamptz,
    status          text        NOT NULL CHECK (status IN ('RUNNING', 'SUCCEEDED', 'REJECTED', 'FAILED')),
    data_timestamp  timestamptz,
    places          integer,
    message         text
);
