#!/usr/bin/env bash
# LiquorLux — Maven build
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

cd "${PROJECT_ROOT}"

echo "==> Building LiquorLux (Maven package)..."
mvn -B clean package -DskipTests "$@"

echo "==> Build complete: ${PROJECT_ROOT}/target/alcohol-ecommerce-*.jar"
