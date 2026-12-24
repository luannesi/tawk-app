# 0003. Momentos importantes na transcrição

**Situação:** Aceito · **Data:** 24/12/2026

## Contexto

Durante a reunião não dá tempo de escrever, mas dá para tocar em um botão quando algo importa.

## Decisão

O toque grava uma linha `[hora] Momento importante` no meio da transcrição. O botão aparece durante a gravação, nos três modos, e também na notificação.

Cada trecho leva a hora em que a fala terminou. Por isso o app destaca os trechos que terminaram até 40 segundos antes do toque e o primeiro depois dele. Quando há marcas, o pedido à IA explica o que elas são.

## Consequências

O banco não muda, e a marca vai junto ao copiar, compartilhar e exportar. Quem editar a transcrição pode apagar ou mover a marca como qualquer texto.
