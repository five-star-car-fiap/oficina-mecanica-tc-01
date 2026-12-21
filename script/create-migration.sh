#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Uso: $0 <descricao-da-migration>" >&2
  echo "Exemplo: $0 create-table-xpto" >&2
  exit 1
fi

# Junta argumentos com '-' e normaliza para snake_case em minúsculas
raw_desc="$*"
slug="$(printf '%s' "$raw_desc" \
  | tr '[:upper:]' '[:lower:]' \
  | sed -E 's/[^a-z0-9]+/_/g; s/^_+//; s/_+$//')"

if [ -z "$slug" ]; then
  echo "Descrição inválida: informe letras ou números." >&2
  exit 1
fi

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
project_root="$(cd "$script_dir/.." && pwd)"
migration_dir="${FLYWAY_MIGRATION_DIR:-$project_root/src/main/resources/db/migration}"

mkdir -p "$migration_dir"

timestamp="$(date +%Y%m%d%H%M%S)"
filename="V${timestamp}__${slug}.sql"
filepath="$migration_dir/$filename"

if [ -e "$filepath" ]; then
  echo "Arquivo já existe: $filepath" >&2
  exit 1
fi

cat > "$filepath" <<EOF
-- Migration: ${filename}
-- Created at: $(date -Iseconds)

EOF

echo "$filepath"