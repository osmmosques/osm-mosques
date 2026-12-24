# AGENTS.md

osm-mosques is being restarted from scratch: a public map of mosques from
OpenStreetMap (`specs/SPEC-overview.md`).

The previous implementation is on the branch `old`. Treat it as reference
only.

## Specs and tasks

- Specifications live in `specs/`; superseded or fully implemented ones move
  to `specs/finished/`.
- Tasks live in `tasks/`; completed ones move to `tasks/finished/`.
- Both directories are committed. Move tracked files with `git mv` and update
  references to the old path.
- The repository is public. Tracked specs and tasks stay in broad strokes;
  details, deployment specifics and anything privacy-relevant go into the
  Git-ignored `local/` and are not committed.

## Commits

Split specification, code and documentation changes into separate commits, in
that order. Specification is `specs/`; code is functional source and config
files; documentation is what describes or instructs (`AGENTS.md`,
`CLAUDE.md`, `README.md`, `tasks/`).
