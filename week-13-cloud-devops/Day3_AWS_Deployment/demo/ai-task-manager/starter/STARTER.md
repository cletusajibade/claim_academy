# Starter — Week 13 Day 3: deploy to AWS

Already done for you (read it, don't type it):
- Days 1–2: Dockerfiles, `compose.yaml`, the `prod` profile, the CI jobs and the `images` job
- `deploy/server-setup.sh` (EC2 user data), `deploy/deploy.sh`, `deploy/env.production.example`
- The `caddy` and `web` services in `deploy/compose.prod.yaml`, the SSH setup step of the `deploy` job
- `DEPLOY.md`: the AWS console steps, in order

You write (search for `>> TODO`):

| TODO | File | What |
|---|---|---|
| A | `deploy/Caddyfile` | the site block: HTTPS for `{$DOMAIN}`, everything to `web:80` |
| B | `deploy/compose.prod.yaml` | the `api` service's environment (all values from `.env`) |
| C | `.github/workflows/pipeline.yml` | the `deploy` job: copy the files, run `deploy.sh <sha>`, smoke test |

Done when `https://<your domain>` shows the app with a padlock, and a push to `main` with a changed
task title appears live a few minutes later without you touching the server.
