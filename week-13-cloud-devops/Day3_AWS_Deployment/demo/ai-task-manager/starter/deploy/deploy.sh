#!/usr/bin/env bash
# =====================================================================
# Runs ON the EC2 server (Week 13 Day 3):   /opt/taskmanager/deploy.sh <image tag>
# The pipeline calls it with the commit SHA; you can also run it by hand.
# Rollback = run it again with an older SHA.
# =====================================================================
set -euo pipefail
cd "$(dirname "$0")"

export TAG="${1:-latest}"
set -a; source .env; set +a          # DOMAIN, DB_*, ANTHROPIC_API_KEY ... (this file never leaves the server)
COMPOSE="docker compose -f compose.prod.yaml"

echo "Deploying $TAG ..."
$COMPOSE pull                         # download the images of this commit
$COMPOSE up -d --remove-orphans       # recreate only the containers whose image changed

echo "Waiting for https://$DOMAIN/actuator/health (first start can take 2 minutes) ..."
for i in $(seq 1 36); do
  if curl -fsS "https://$DOMAIN/actuator/health" | grep -q '"UP"'; then
    echo "UP: $TAG is live on https://$DOMAIN"
    docker image prune -f > /dev/null  # delete old images (the disk is small)
    exit 0
  fi
  sleep 5
done

echo "NOT healthy after 3 minutes. Last API log lines:"
$COMPOSE logs --tail 60 api
exit 1
