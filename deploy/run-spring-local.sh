#!/usr/bin/env bash
# Run Spring Boot on the host while Docker provides Redis, MySQL, Cassandra, etc.
# Prerequisite: ./deploy/up.sh dev --local-spring (or --without-spring; or omit compose_spring.yml in compose).
set -euo pipefail
set +H 2>/dev/null || true  # avoid history expansion on passwords with !

STACK_ENV="${1:-dev}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
ENV_FILE="$SCRIPT_DIR/env/${STACK_ENV}.env"
OVERLAY="$SCRIPT_DIR/env/local-spring-host.env"

if [[ ! -f "$ENV_FILE" ]]; then
  echo "Missing env file: $ENV_FILE" >&2
  exit 1
fi

load_env_file() {
  local f="$1"
  [[ -f "$f" ]] || return 0
  while IFS= read -r line || [[ -n "$line" ]]; do
    line="${line//$'\r'/}"
    line="${line#"${line%%[![:space:]]*}"}"
    line="${line%"${line##*[![:space:]]}"}"
    [[ -z "$line" || "$line" == \#* ]] && continue
    [[ "$line" != *=* ]] && continue
    local key="${line%%=*}"
    local val="${line#*=}"
    key="${key%"${key##*[![:space:]]}"}"
    key="${key#"${key%%[![:space:]]*}"}"
    val="${val%"${val##*[![:space:]]}"}"
    val="${val#"${val%%[![:space:]]*}"}"
    export "${key}=${val}"
  done < "$f"
}

load_env_file "$ENV_FILE"

export DB_HOST="127.0.0.1"
export DB_PORT="3306"
export DB_USER="${MYSQL_USER:-appuser}"
export DB_PASSWORD="${MYSQL_PASSWORD:-}"
export DB_NAME="${MYSQL_DATABASE:-chat}"

export REDIS_HOST="127.0.0.1"
export REDIS_PORT="6379"
export REDIS_PASSWORD="${REDIS_PASSWORD:-}"
export REDIS_DB="${REDIS_DB:-8}"
export REDIS_TIMEOUT="${REDIS_TIMEOUT:-2000}"

export CASSANDRA_HOST="127.0.0.1"
export CASSANDRA_PORT="9042"
export CASSANDRA_DC="${CASSANDRA_DC:-datacenter1}"
export CASSANDRA_KEYSPACE="${CASSANDRA_KEYSPACE:-chat}"
export CASSANDRA_USER="${CASSANDRA_USER:-cassandra}"
export CASSANDRA_PASS="${CASSANDRA_PASS:-cassandra}"

export ROCKETMQ_NAME_SERVER="127.0.0.1:9876"

export MINIO_ENDPOINT="http://127.0.0.1:9000"
export MINIO_ACCESS_KEY="${MINIO_ROOT_USER:-minio}"
export MINIO_SECRET_KEY="${MINIO_ROOT_PASSWORD:-}"

export GEO_HOST="127.0.0.1"
export GEO_PORT="4545"

export CENTRIFUGE_SOCKET_URL="ws://127.0.0.1:8865/connection/websocket"
export CENTRIFUGE_BROWSER_SOCKET_URL="ws://127.0.0.1:8865/connection/websocket"
export APP_API_BASE="http://127.0.0.1:8866"

export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:--Drocketmq.client.logRoot=/tmp/rocketmqlogs}"

load_env_file "$OVERLAY"

CHAT_JAVA="$ROOT/chat-java"
if [[ ! -d "$CHAT_JAVA" ]]; then
  echo "Missing directory: $CHAT_JAVA" >&2
  exit 1
fi

echo ""
echo "=== Spring Boot (local JVM) ==="
echo "Env file (secrets): $ENV_FILE"
echo "Optional overlay  : $OVERLAY"
echo "Working directory : $CHAT_JAVA"
echo ""
echo "Prerequisite: Docker stack WITHOUT spring (compose_spring.yml omitted)."
echo ""

cd "$CHAT_JAVA"
if [[ -x ./mvnw ]]; then
  exec ./mvnw spring-boot:run
elif [[ -f ./mvnw ]]; then
  exec bash ./mvnw spring-boot:run
else
  echo "No mvnw in $CHAT_JAVA" >&2
  exit 1
fi
