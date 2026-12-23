# 0004. Três modos de uso em todos os apps

**Situação:** Aceito, revisto em 23/12/2026 · **Data:** 23/12/2026

## Contexto

Os modos se chamavam Ultra minimalista, Minimalista e Avançado. Os dois primeiros mostravam quase a mesma tela: o menor só escondia a busca ou um botão, e cada app fazia isso do seu jeito.

## Decisão

Os modos se chamam **Zen**, **Minimal** e **Pro**. Cada um tem um esqueleto próprio, igual em todos os apps e feito com os componentes de `familia` (`Structure.kt`):

| Modo | Topo | Meio | Fim |
|---|---|---|---|
| **Zen** | Só a engrenagem | Uma coisa em foco, em destaque | Uma ação na largura toda e, acima, um link discreto para o resto |
| **Minimal** | Nome e engrenagem | Busca e lista | A ação principal e, no máximo, uma secundária |
| **Pro** | Nome, ações e engrenagem | Busca, filtros e lista, com seleção e detalhes | As mesmas ações do Minimal, nos mesmos lugares |

| App | Em foco no Zen | Ação do Zen |
|---|---|---|
| Klip | A última coleta | Abrir |
| Nyte | Quanto a tela está escura | Ligar ou desligar |
| Lyst | O que falta comprar | Adicionar item |
| Tawk | A última nota | Gravar e transcrever |
| Skan | O último documento | Digitalizar |

- Instalação nova começa no Minimal. Quem atualiza de uma versão sem modos começa no Pro.
- Trocar de modo nunca apaga dados nem ajustes: o que some da tela continua guardado.
- Recurso novo entra no Pro. Desce de modo só se quase todo mundo precisar dele sem configurar nada.
- Avisos de segurança, erros e desfazer aparecem em todos os modos.
- A troca fica em Ajustes, sempre como o primeiro item.

## Consequências

Quem conhece um modo em um app sabe usá-lo nos outros. Cada tela nova é pensada e testada nos três. Os nomes gravados (`ULTRA`, `MINIMAL` e `FULL`) não mudam, para não perder a escolha de quem já usa.
