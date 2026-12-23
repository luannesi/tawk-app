# 0013. Estados dos widgets

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

O widget do Nyte invertia as cores quando o filtro estava ligado: fundo claro e lua preta. Um quadrado claro na tela inicial destoava dos outros ícones da família.

## Decisão

O fundo do widget é sempre `#0B0B0B`. O estado aparece só no símbolo: em linha `#D9D9D6` quando desligado e todo preenchido de branco quando ligado. O widget usa um símbolo próprio, diferente do de outro app da família.

## Consequências

O widget combina com o ícone do app nos dois estados. A forma também muda, então o estado não depende só da cor.
