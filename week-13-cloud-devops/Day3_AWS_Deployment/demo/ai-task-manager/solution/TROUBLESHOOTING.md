# Troubleshooting log

Write down every problem you hit while containerizing, building the pipeline and deploying:
the next person (or you, in three months) will thank you.

| # | Symptom (exact error) | Cause | Fix | How we found it |
|---|---|---|---|---|
| 1 | `ssh: connect to host ... port 22: Operation timed out` | Security group: SSH only allowed from my OLD IP | Edit inbound rule 22 → My IP | AWS console → instance → Security tab |
| 2 | | | | |

## Commands that help

```bash
docker compose -f compose.prod.yaml ps                 # what is running, restarting, exited?
docker compose -f compose.prod.yaml logs -f --tail 100 api
docker compose -f compose.prod.yaml logs caddy         # certificate problems
sudo journalctl -u docker --since "10 min ago"         # the Docker service itself
sudo cat /var/log/cloud-init-output.log                # did the user data script work?
free -h && df -h                                       # memory and disk
docker run --rm -it postgres:17-alpine psql "postgresql://taskapp@<rds-endpoint>:5432/taskdb"   # can we reach RDS?
```
