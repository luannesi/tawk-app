# 0013. Widgets

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

O widget do Nyte invertia as cores quando o filtro estava ligado: fundo claro e lua preta. Um quadrado claro na tela inicial destoava dos outros ícones da família.

## Decisão

O fundo do widget é sempre `#0B0B0B`. O estado aparece só no símbolo: em linha `#D9D9D6` quando desligado e todo preenchido de branco quando ligado. O widget usa um símbolo próprio, diferente do de outro app da família.

Todo app tem um widget de um toque para a sua ação mais rápida, com o mesmo desenho e o mesmo código (`QuickWidget`, na base comum). O desenho vem de `familia/ferramentas/gerar-icone-widget.py`.

| App | Widget | Símbolo |
|---|---|---|
| Klip | Nota de voz | `audio-waveform` |
| Nyte | Liga e desliga; outro, maior, com os perfis | `moon` |
| Lyst | Adiciona itens a uma lista escolhida | `list-plus` |
| Tawk | Grava uma reunião; fica cheio enquanto grava | `circle-dot` |
| Skan | Abre a câmera | `scan-line` |

O que o widget dispara só pode ser aberto pelo próprio app quando liga o microfone ou grava dados.

## Consequências

O widget combina com o ícone do app nos dois estados. A forma também muda, então o estado não depende só da cor.
