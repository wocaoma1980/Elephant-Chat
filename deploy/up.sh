#!/usr/bin/env bash
# Same stack as deploy/up.ps1. Omit Spring with --without-spring or --local-spring (IDE + Docker).
set -euo pipefail

ENV_NAME="dev"
WITHOUT_SPRING=false
for a in "$@"; do
  if [[ "$a" == "--without-spring" || "$a" == "-WithoutSpring" || "$a" == "--local-spring" ]]; then
    WITHOUT_SPRING=true
  elif [[ "$a" == "-h" || "$a" == "--help" ]]; then
    echo "Usage: $0 [ENV] [--without-spring|--local-spring]"
    echo "  Full Docker (default): $0 dev"
    echo "  Spring on host, rest in Docker: $0 dev --local-spring  then  ./deploy/run-spring-local.sh dev"
    echo "  ENV defaults to dev. Example: $0 qa --local-spring"
    exit 0
  elif [[ "$a" != --* ]]; then
    ENV_NAME="$a"
  fi
done

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENV_FILE="$ROOT/deploy/env/${ENV_NAME}.env"

if [[ ! -f "$ENV_FILE" ]]; then
  echo "Missing: $ENV_FILE" >&2
  exit 1
fi

FILES=(
  -f "$ROOT/docker/compose_infra.yml"
  -f "$ROOT/docker/compose_gateway.yml"
  -f "$ROOT/docker/compose_go.yml"
  -f "$ROOT/docker/compose_ipservice.yml"
)
if [[ "$WITHOUT_SPRING" != true ]]; then
  FILES+=(-f "$ROOT/docker/compose_spring.yml")
fi
FILES+=(
  -f "$ROOT/docker/compose_frontend.yml"
  -f "$ROOT/docker/compose_nginx.yml"
  -f "$ROOT/docker/compose_telegram_watcher.yml"
)

echo "=== Elephant-Chat stack up ==="
echo "Environment: $ENV_NAME"
if [[ "$WITHOUT_SPRING" == true ]]; then
  echo "Spring in Docker: false"
else
  echo "Spring in Docker: true"
fi
echo "Env file: $ENV_FILE"
echo ""

cd "$ROOT"
docker compose --env-file "$ENV_FILE" "${FILES[@]}" up -d --build
docker compose --env-file "$ENV_FILE" "${FILES[@]}" ps

echo ""
if [[ "$WITHOUT_SPRING" == true ]]; then
  echo "Spring on host: ./deploy/run-spring-local.sh $ENV_NAME"
else
  echo "Spring (container): http://127.0.0.1:22599"
fi
