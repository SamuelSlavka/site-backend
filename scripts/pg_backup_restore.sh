#!/usr/bin/env bash
set -euo pipefail

# Simple helper to create/restore logical Postgres dumps using docker-compose.
# Usage:
#   ./scripts/pg_backup_restore.sh backup    -> creates a timestamped dump in ./db-backups/
#   ./scripts/pg_backup_restore.sh restore <dump-file> -> restores from dump-file

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ROOT_DIR/db-backups"

cmd=${1:-}
case "$cmd" in
  backup)
    ts=$(date +"%F_%H%M%S")
    out="$ROOT_DIR/db-backups/backup-$ts.sql"
    echo "Creating logical backup to $out"
    cid=$(docker-compose ps -q postgres || true)
    if [ -n "$cid" ]; then
      docker exec -i "$cid" pg_dumpall -U "${POSTGRES_USER:-admin}" > "$out"
    else
      docker-compose run --rm postgres sh -c "pg_dumpall -U \"${POSTGRES_USER:-admin}\"" > "$out"
    fi
    echo "Backup saved: $out"
    ;;

  restore)
    dumpfile=${2:-}
    if [ -z "$dumpfile" ]; then
      echo "Usage: $0 restore <dump-file>" >&2
      exit 2
    fi
    if [ ! -f "$dumpfile" ]; then
      echo "Dump file not found: $dumpfile" >&2
      exit 2
    fi
    echo "Restoring from $dumpfile"
    cid=$(docker-compose ps -q postgres || true)
    if [ -n "$cid" ]; then
      cat "$dumpfile" | docker exec -i "$cid" psql -U "${POSTGRES_USER:-admin}"
    else
      cat "$dumpfile" | docker-compose run --rm -T postgres sh -c "psql -U \"${POSTGRES_USER:-admin}\""
    fi
    echo "Restore complete"
    ;;

  *)
    echo "Usage: $0 {backup|restore <dump-file>}"
    exit 2
    ;;
esac
