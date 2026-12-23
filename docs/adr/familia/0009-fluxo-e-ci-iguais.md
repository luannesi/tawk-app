# 0009. Fluxo de trabalho e CI iguais

**Situação:** Aceito · **Data:** 22/12/2026

## Contexto

Cada repositório tinha uma organização.

## Decisão

Nada entra na `main` sem pull request e CI verde. A CI confere a base da família, o estilo do código (ktlint), os testes e o Android Lint, abre as telas nos três modos e atualiza o release **teste** com o APK e as imagens.

Todos têm README, CHANGELOG, `situacao-projeto.md`, CONTRIBUTING, `docs/adr`, `docs/assinatura-apk.md` e modelos de pull request e de problema.

## Consequências

Aprender um repositório é aprender todos. Cada pull request leva alguns minutos de CI.
