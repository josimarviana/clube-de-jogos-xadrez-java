#!/usr/bin/env bash
# Roda os testes de algumas aulas e falha se algum não passar.
# Uso: bash tests/confere-aulas.sh [NN NN ...]
#   Sem números, usa as aulas listadas em aulas-feitas.txt (uma por linha).
set -u
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
if [ $# -gt 0 ]; then aulas="$*"; else aulas="$(grep -Eo '^[0-9]+' "$RAIZ/aulas-feitas.txt" 2>/dev/null)"; fi
[ -n "$aulas" ] || { echo "Nenhuma aula marcada como feita em aulas-feitas.txt."; exit 0; }
filtro=""
for n in $aulas; do
  NN=$(printf '%02d' "$((10#$n))")
  ls "$RAIZ/tests/aula$NN"/*Test.java >/dev/null 2>&1 || { echo "aula $NN: os testes chegam com a aula"; continue; }
  filtro="${filtro:+$filtro,}aula$NN.*Test"
done
[ -n "$filtro" ] || exit 0
cd "$RAIZ" && mvn -B -q test -Dtest="$filtro" -Dsurefire.failIfNoSpecifiedTests=false
