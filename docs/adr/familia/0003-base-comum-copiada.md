# 0003. Base comum copiada, com conferência automática

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

Tema, componentes, ícones e modos precisam ser iguais em cinco repositórios separados. Publicar uma biblioteca exigiria mais um repositório e uma chave de acesso em cada CI; um repositório único juntaria apps com ciclos diferentes.

## Decisão

A pasta `familia/` é um módulo Gradle idêntico em todos os repositórios. Junto dela são iguais os ADRs da família, o catálogo de versões, a CI, o `CONTRIBUTING.md` e o `.editorconfig`.

`ferramentas/base-familia.sh` cuida disso: `conferir` (roda na CI e falha se algo mudou sem querer), `somar` (aceita uma mudança) e `copiar` (leva a base para outro app). A versão fica em `familia/versao-base.txt`.

## Consequências

Um ajuste visual é feito uma vez e copiado para os outros quatro. A CI de cada app confere só a própria cópia; comparar `base-familia.sha256` entre repositórios mostra se algum ficou para trás. Se a cópia virar incômodo, o caminho natural é um repositório único.
