#!/usr/bin/env bash
# LiquorLux — start app + MySQL with Docker Compose
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

cd "${PROJECT_ROOT}"

if [[ -f ".env" ]]; then
  echo "==> Loading .env"
  set -a
  # shellcheck disable=SC1091
  source ".env"
  set +a
fi

echo "==> Starting LiquorLux stack..."
docker compose up -d --build "$@"

echo "==> Waiting for app health..."
for i in $(seq 1 30); do
  if curl -fsS "http://localhost:${SERVER_PORT:-8080}/api/categories/meta" >/dev/null 2>&1; then
    echo "==> App is up: http://localhost:${SERVER_PORT:-8080}"
    exit 0
  fi
  sleep 5
done

echo "WARN: App did not respond in time. Check logs: docker compose logs -f app"
exit 1
