#!/usr/bin/env bash
set -euo pipefail
BACKUP_FILE="${1:?Usage: ./restore-postgres.sh <backup_file.sql>}"
CONTAINER="${POSTGRES_CONTAINER:-infra-postgres-1}"
DB_NAME="${POSTGRES_DB:-merugu_college_erp}"

cat "$BACKUP_FILE" | docker exec -i "$CONTAINER" psql -U postgres -d "$DB_NAME"
echo "Restore completed from $BACKUP_FILE"
