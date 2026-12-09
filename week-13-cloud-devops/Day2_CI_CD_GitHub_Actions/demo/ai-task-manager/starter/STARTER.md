# Starter — Week 13 Day 2: the CI/CD pipeline

Already done for you (read it, don't type it):
- Everything from Day 1 (Dockerfiles, `compose.yaml`, `prod` profile)
- `web/package-lock.json` (commit it: `npm ci` and the web image need it)
- The `web-checks` job and the login step of the `images` job

You write in `.github/workflows/pipeline.yml` (search for `>> TODO`):

| TODO | What |
|---|---|
| A | the triggers (`on`): push and pull request to `main`, `workflow_dispatch` |
| B | the `api-tests` steps: Java 17 with the Maven cache, `mvn -B verify` |
| C | the `images` job: `needs`, `if`, `permissions`, build + push both images |

Done when: a pull request shows 2 green checks; a broken test makes the run red and no image is pushed;
a push to `main` publishes `task-manager-api` and `task-manager-web` in your GitHub Packages.
