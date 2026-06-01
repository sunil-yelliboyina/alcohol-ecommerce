#!/usr/bin/env bash
# LiquorLux — build Docker image
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

IMAGE_NAME="${IMAGE_NAME:-liquorlux/alcohol-ecommerce}"
IMAGE_TAG="${IMAGE_TAG:-latest}"

cd "${PROJECT_ROOT}"

echo "==> Building Docker image ${IMAGE_NAME}:${IMAGE_TAG}..."
docker build -t "${IMAGE_NAME}:${IMAGE_TAG}" .

echo "==> Docker image ready: ${IMAGE_NAME}:${IMAGE_TAG}"
