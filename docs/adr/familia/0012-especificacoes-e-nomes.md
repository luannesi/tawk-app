# 0012. Especificações em repositório próprio e nomes de arquivos

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

As regras da família estavam espalhadas entre os apps, a skill de estilo e as conversas. Os arquivos misturavam maiúsculas, `_` e nomes longos.

## Decisão

- As especificações ficam em `luannesi/especificacoes-software` e valem para todo software. Se um app e a especificação divergirem, a especificação vence, a menos que um ADR explique a exceção.
- Todo arquivo segue o guia de nomenclatura. `ferramentas/conferir-nomes.py` falha na CI quando um nome foge dele.
- Os arquivos que os apps geram para a pessoa também seguem o guia: PDF e JPG do Skan, coletas do Klip e o APK publicado.
- Exceções: nomes exigidos por linguagem ou ferramenta (`README.md`, `AndroidManifest.xml`, classes Kotlin, recursos do Android) e o número na frente dos ADRs, que serve para citá-los.

## Consequências

Os nomes já gravados nos aparelhos e nos repositórios de dados não mudam, para não quebrar vínculos: o padrão vale para o que for criado daqui em diante.
