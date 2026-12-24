# 0004. Cópia das notas no GitHub

**Situação:** Aceito · **Data:** 24/12/2026

## Contexto

As notas só existiam no celular ([ADR 0015 da família](../familia/0015-copia-no-github.md)).

## Decisão

Cada nota é um arquivo Markdown em `notas/`, com data e título no nome. Ele se lê no GitHub e volta inteiro para o app: marcas invisíveis separam notas, texto da IA e transcrição. O instante de criação identifica a nota, então restaurar não repete nem troca o que já existe. A nota em gravação espera o fim.

## Consequências

As conversas com a IA e os modelos de nota não vão na cópia. Notas de trabalho podem ter restrição da empresa: a tela avisa antes de ligar.
