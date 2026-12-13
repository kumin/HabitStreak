#!/usr/bin/env bash
# Runs the backend tests (unit + Testcontainers integration tests).
# On this Mac `docker` is Podman, so point Testcontainers at the Podman socket.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"

if command -v podman >/dev/null 2>&1 && [ -z "${DOCKER_HOST:-}" ]; then
  DOCKER_HOST="unix://$(podman machine inspect --format '{{.ConnectionInfo.PodmanSocket.Path}}')"
  export DOCKER_HOST
  # Ryuk (the cleanup container) needs the host socket mounted, which rootless Podman doesn't allow.
  export TESTCONTAINERS_RYUK_DISABLED=true
fi

exec mvn -B -f "$ROOT/backend/pom.xml" verify "$@"
