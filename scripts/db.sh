#!/usr/bin/env bash
# Starts the local dev database: Postgres 17 on 127.0.0.1:5433 (5432 is used by another project).
# `docker` here may be Podman; plain `docker run` works with both, compose isn't needed.
# The password lives in the git-ignored .env; the first run generates a random one.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ENV_FILE="$ROOT/.env"
NAME=habitstreak-postgres

if [ ! -f "$ENV_FILE" ]; then
  if docker container inspect "$NAME" >/dev/null 2>&1; then
    echo "$NAME already exists but .env is missing." >&2
    echo "Put its password in .env as DB_PASSWORD=..., or start fresh with:" >&2
    echo "  docker rm -f $NAME && docker volume rm habitstreak-pgdata" >&2
    exit 1
  fi
  printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 16)" > "$ENV_FILE"
  chmod 600 "$ENV_FILE"
  echo "Wrote a random DB_PASSWORD to .env (git-ignored)"
fi
set -a
# shellcheck source=/dev/null
. "$ENV_FILE"
set +a

if docker container inspect "$NAME" >/dev/null 2>&1; then
  docker start "$NAME" >/dev/null
  echo "Started existing $NAME on 127.0.0.1:5433"
else
  docker run -d --name "$NAME" \
    -p 127.0.0.1:5433:5432 \
    -e POSTGRES_DB=habitstreak \
    -e POSTGRES_USER=habitstreak \
    -e POSTGRES_PASSWORD="$DB_PASSWORD" \
    -v habitstreak-pgdata:/var/lib/postgresql/data \
    postgres:17-alpine >/dev/null
  echo "Created $NAME on 127.0.0.1:5433"
fi

# Wait until Postgres accepts connections.
for _ in $(seq 1 30); do
  if docker exec "$NAME" pg_isready -U habitstreak -d habitstreak >/dev/null 2>&1; then
    echo "Postgres is ready"
    exit 0
  fi
  sleep 1
done
echo "Postgres did not become ready in 30s" >&2
exit 1
