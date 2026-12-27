# CI/CD

- [ ] GitHub: build and test (`./mvnw verify`, which needs Docker for the
      database tests) on pushes and pull requests
- [ ] Dependency updates: nothing proposes any for this repository, including
      the database image the tests use. The Dependabot runs that failed on
      2026-12-24 have not recurred; there is no configuration for it here
- [ ] Container images: build, tag and publish
- [ ] Deployment, kept outside this repository

The translation files are already checked (`.github/workflows/messages.yml`).
