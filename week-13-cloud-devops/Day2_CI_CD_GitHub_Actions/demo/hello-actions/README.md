# hello-actions (Week 13, Day 2) — live coding

Day 1's `hello-docker` app plus two GitHub Actions workflows:

| Workflow | Runs on | What it shows |
|---|---|---|
| `.github/workflows/hello.yml` | every push, or the "Run workflow" button | triggers, jobs, steps, `run` vs `uses`, expressions `${{ }}`, the empty runner |
| `.github/workflows/ci.yml` | push and pull request to `main` | tests on every change; a Docker image pushed to `ghcr.io` only when the tests pass on `main` |

**Teach it with `STEPS.md`.** Needs a GitHub account and an empty GitHub repository. No secrets to add:
the image push uses the `GITHUB_TOKEN` that GitHub creates for every run.
