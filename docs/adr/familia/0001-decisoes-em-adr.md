# 0001. Registrar as decisões em ADR

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

As decisões estavam espalhadas em conversas e no `situacao-projeto.md`. Ao voltar a um app, não dava para saber por que algo era assim.

## Decisão

Cada decisão importante vira um ADR (registro de decisão de arquitetura), curto, em português, com contexto, decisão e consequências.

- `docs/adr/familia/`: decisões que valem para todos os apps. A pasta é igual em todos os repositórios.
- `docs/adr/app/`: decisões só daquele app.
- Um ADR aceito não é reescrito. Se a decisão mudar, um novo ADR o substitui e o antigo passa a **Substituído por NNNN**.
- Situações possíveis: Proposto, Aceito, Substituído, Recusado.

## Consequências

Todo pull request que muda uma decisão traz o ADR junto. O `situacao-projeto.md` fica só com a situação atual e as pendências.
