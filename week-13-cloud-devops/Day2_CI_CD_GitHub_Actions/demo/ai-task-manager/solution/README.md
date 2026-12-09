# AI Task Manager — Week 13, Day 2: a CI/CD pipeline

Day 1's containerized Task Manager plus a **GitHub Actions** pipeline in `.github/workflows/pipeline.yml`.

```
push / pull request ─┬─► API tests (mvn verify) ─────┐
                     └─► Web lint + build (npm) ─────┴─both green + main─► Docker images → ghcr.io
                                                                           (task-manager-api, task-manager-web)
                                                                           tags: <commit sha> and latest
```

| What's new on Day 2 | Where |
|---|---|
| CI: tests and checks on every push and pull request | `pipeline.yml` jobs `api-tests`, `web-checks` |
| Images built and pushed only from a green `main` | `pipeline.yml` job `images` |
| `package-lock.json` committed (needed by `npm ci` and the web image) | `web/package-lock.json` |

No secrets to add: tests need no API key, and the push uses the `GITHUB_TOKEN` GitHub creates for each run.
After the first push to `main`: your GitHub profile → **Packages** shows both images.
Protect `main` (Settings → Rules/Branches): require a pull request and the two check jobs.
