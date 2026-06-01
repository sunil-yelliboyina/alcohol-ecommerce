#!/usr/bin/env bash
# LiquorLux — run unit tests with JaCoCo coverage
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

cd "${PROJECT_ROOT}"

echo "==> Running tests with coverage..."
mvn -B clean verify "$@"

echo "==> Tests complete. Coverage report: target/site/jacoco/index.html"
