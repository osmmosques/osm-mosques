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
  new detail starts in the Git-ignored `local/` and moves into the tracked
  directories only with the owner's approval. Deployment specifics and
  anything private stay in `local/`.

## Build

`./mvnw verify`; see `specs/SPEC-architecture.md`.

## Checkpoints

Commit after each unit of work, once it builds and its tests pass, and tell the
owner that a checkpoint is reached, naming the commits. Do not endanger
earlier work: no rewriting of history, and no discarding of changes or data
without approval. Push when the owner asks.

## Commits

Split specification, code and documentation changes into separate commits, in
that order. Specification is `specs/`; code is functional source and config
files; documentation is what describes or instructs (`AGENTS.md`,
`CLAUDE.md`, `README.md`, `tasks/`).
