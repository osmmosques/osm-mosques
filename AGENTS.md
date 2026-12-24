# AGENTS.md

osm-mosques is being restarted from scratch. Purpose, architecture and tooling
are not decided yet; record them in `specs/` as they are agreed.

The previous implementation is on the branch `old`. Treat it as reference
only.

## Specs and tasks

- Specifications live in `specs/`; superseded or fully implemented ones move
  to `specs/finished/`.
- Tasks live in `tasks/`; completed ones move to `tasks/finished/`.
- Both directories are committed. Move tracked files with `git mv` and update
  references to the old path.

## Commits

Split specification, code and documentation changes into separate commits, in
that order. Specification is `specs/`; code is functional source and config
files; documentation is what describes or instructs (`AGENTS.md`,
`CLAUDE.md`, `README.md`, `tasks/`).
