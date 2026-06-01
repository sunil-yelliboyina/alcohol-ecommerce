#!/usr/bin/env bash
# LiquorLux — full CI pipeline (build, test, SonarQube, Docker)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

RUN_SONAR="${RUN_SONAR:-true}"
RUN_DOCKER="${RUN_DOCKER:-true}"
IMAGE_NAME="${IMAGE_NAME:-liquorlux/alcohol-ecommerce}"
IMAGE_TAG="${IMAGE_TAG:-${BUILD_NUMBER:-latest}}"

cd "${PROJECT_ROOT}"

echo "========================================"
echo " LiquorLux CI Pipeline"
echo " Project : ${PROJECT_ROOT}"
echo " Sonar   : ${RUN_SONAR}"
echo " Docker  : ${RUN_DOCKER}"
echo "========================================"

bash "${SCRIPT_DIR}/build.sh"
bash "${SCRIPT_DIR}/test.sh"

if [[ "${RUN_SONAR}" == "true" ]]; then
  if [[ -n "${SONAR_TOKEN:-}" ]]; then
    bash "${SCRIPT_DIR}/sonar.sh"
  else
    echo "==> Skipping SonarQube (SONAR_TOKEN not set)"
  fi
fi

if [[ "${RUN_DOCKER}" == "true" ]]; then
  export IMAGE_NAME IMAGE_TAG
  bash "${SCRIPT_DIR}/docker-build.sh"
fi

echo "========================================"
echo " CI Pipeline finished successfully"
echo "========================================"
