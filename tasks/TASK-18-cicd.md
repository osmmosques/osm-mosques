# CI/CD

- [x] GitHub: build and test (`./mvnw verify`, which needs Docker for the
      database tests) on pushes and pull requests
- [x] Dependency updates with Renovate (`renovate.json`)
- [ ] Before the site goes public: decide how often Renovate proposes updates
      (daily until then)
- [x] Container images: published to `ghcr.io/osmmosques/osm-mosques/` from
      `main`
- [ ] Deployment, kept outside this repository

The translation files are already checked (`.github/workflows/messages.yml`).
