-- The bounding box a run was limited to, as "south,west,north,east"; NULL for the whole world.
ALTER TABLE osm.import_run ADD COLUMN area text;
