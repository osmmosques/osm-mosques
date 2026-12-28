# CI/CD

- [x] GitHub: build and test (`./mvnw verify`, which needs Docker for the
      database tests) on pushes and pull requests
- [ ] Dependency updates with Renovate. Configured in `renovate.json`; open:
      install the Renovate app for this repository only, then check its first
      pull requests
- [ ] Before the site goes public: decide how often Renovate proposes updates
      (daily until then)
- [ ] Container images: build, tag and publish
- [ ] Deployment, kept outside this repository

The translation files are already checked (`.github/workflows/messages.yml`).
