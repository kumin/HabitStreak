#!/usr/bin/env bash
# Runs the API on http://127.0.0.1:8080 against the dev database (start that with scripts/db.sh).
# Loads the database password from the git-ignored .env.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
if [ ! -f "$ROOT/.env" ]; then
  echo "No .env yet: run scripts/db.sh first." >&2
  exit 1
fi
set -a
# shellcheck source=/dev/null
. "$ROOT/.env"
set +a

exec mvn -B -f "$ROOT/backend/pom.xml" spring-boot:run "$@"
