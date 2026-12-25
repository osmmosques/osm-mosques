# CI/CD

- [ ] GitHub: build and test (`./mvnw verify`, which needs Docker for the
      database tests) on pushes and pull requests
- [ ] Dependency updates: configure them; find out why the current update runs
      fail
- [ ] Container images: build, tag and publish
- [ ] Deployment, kept outside this repository

The translation files are already checked (`.github/workflows/messages.yml`).
