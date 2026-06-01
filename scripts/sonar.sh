#!/usr/bin/env bash
# LiquorLux — SonarQube static analysis
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

SONAR_HOST_URL="${SONAR_HOST_URL:-http://localhost:9000}"
SONAR_TOKEN="${SONAR_TOKEN:-}"
SONAR_PROJECT_KEY="${SONAR_PROJECT_KEY:-liquorlux-alcohol-ecommerce}"

if [[ -z "${SONAR_TOKEN}" ]]; then
  echo "ERROR: SONAR_TOKEN is required."
  echo "  export SONAR_HOST_URL=http://your-sonarqube:9000"
  echo "  export SONAR_TOKEN=your_sonar_token"
  exit 1
fi

cd "${PROJECT_ROOT}"

echo "==> Running tests + JaCoCo (required for Sonar coverage)..."
mvn -B clean verify -DskipTests=false

echo "==> Uploading analysis to SonarQube at ${SONAR_HOST_URL}..."
mvn -B sonar:sonar \
  -Dsonar.projectKey="${SONAR_PROJECT_KEY}" \
  -Dsonar.host.url="${SONAR_HOST_URL}" \
  -Dsonar.token="${SONAR_TOKEN}" \
  "$@"

echo "==> SonarQube analysis complete."
