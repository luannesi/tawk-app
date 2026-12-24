#!/usr/bin/env bash
# Mantém a base comum igual em todos os apps da família (docs/adr/familia/0003).
#   ferramentas/base-familia.sh conferir            falha se a base daqui foi alterada sem atualizar a soma
#   ferramentas/base-familia.sh somar               grava a soma depois de uma mudança intencional
#   ferramentas/base-familia.sh copiar ../outro-app leva a base daqui para outro repositório
set -euo pipefail
cd "$(dirname "$0")/.."
BASE=(familia docs/adr/familia ferramentas/base-familia.sh ferramentas/conferir-nomes.py gradle/libs.versions.toml gradle/wrapper .editorconfig .github/workflows CONTRIBUTING.md CLAUDE.md)

arquivos() { find "${BASE[@]}" -type f ! -path '*/build/*' ! -path '*/__pycache__/*' ! -name base-familia.sha256 | LC_ALL=C sort; }

case "${1:-conferir}" in
  conferir) sha256sum --quiet -c base-familia.sha256 && [ "$(arquivos | wc -l)" = "$(wc -l < base-familia.sha256)" ] &&
              echo "Base da família $(cat familia/versao-base.txt) intacta" ||
              { echo "A base da família mudou. Aplique a mudança em todos os apps e rode: ferramentas/base-familia.sh somar"; exit 1; } ;;
  somar) arquivos | tr '\n' '\0' | xargs -0 sha256sum > base-familia.sha256; echo "Soma gravada em base-familia.sha256" ;;
  copiar) destino="${2:?informe a pasta do outro repositório}"
          for p in "${BASE[@]}"; do
            rm -rf "${destino:?}/$p"; mkdir -p "$destino/$(dirname "$p")"; cp -r "$p" "$destino/$p"
          done
          rm -rf "$destino/familia/build"; "$destino/ferramentas/base-familia.sh" somar ;;
  *) sed -n '2,5p' "$0"; exit 2 ;;
esac
