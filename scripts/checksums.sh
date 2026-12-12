#!/usr/bin/env sh
# Regenera los ficheros .sha256 de todos los zips en */dist/.
# Ejecutar desde la raíz del repo después de compilar y copiar un zip nuevo a dist/.
set -e
for zip in */dist/*.zip; do
  [ -f "$zip" ] || continue
  dir=$(dirname "$zip"); name=$(basename "$zip")
  (cd "$dir" && sha256sum "$name" > "$name.sha256")
  echo "OK  $zip.sha256"
done
