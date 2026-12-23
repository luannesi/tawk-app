# 0004. Três modos de uso em todos os apps

**Situação:** Aceito, revisto em 23/12/2026 · **Data:** 23/12/2026

## Contexto

Os modos se chamavam Ultra minimalista, Minimalista e Avançado. Os dois primeiros mostravam quase a mesma tela: o menor só escondia a busca ou um botão, e cada app fazia isso do seu jeito.

## Decisão

Os modos se chamam **Zen**, **Minimal** e **Pro**. Cada um tem um esqueleto próprio, igual em todos os apps e feito com os componentes de `familia` (`Structure.kt`):

| Modo | Topo | Abaixo do topo | Meio | Fim |
|---|---|---|---|---|
| **Zen** | Só a engrenagem | Nada | Uma coisa em foco, em destaque | A ação principal na largura toda e, acima, um link discreto que abre a lista |
| **Minimal** | Nome e engrenagem | Busca | Lista | Dois botões: a ação secundária à esquerda, a principal à direita |
| **Pro** | Nome, até duas ações e engrenagem | Busca e filtros | Lista, com seleção e detalhes | Os mesmos dois botões do Minimal |

O esqueleto vale para todos os apps, sem exceção. Nenhum tem abas, menu lateral ou botão flutuante: o que não cabe na tela inicial abre em outra tela, com seta de voltar. A tela inicial é sempre `MainScreen` ou `ZenHome`, da base comum, e o app só preenche os espaços.

| App | Em foco no Zen | Lista | Ação secundária | Ação principal | No topo do Pro | Filtros do Pro |
|---|---|---|---|---|---|---|
| Klip | A última coleta | Coletas por dia | Colar | Nota de voz | Selecionar | Período e origem |
| Nyte | Quanto a tela está escura | Ajuste do filtro e perfis | Timer | Ligar ou desligar | Agenda e regras | Prontos e meus |
| Lyst | Quantos itens faltam | Itens da lista | Listas | Adicionar | Compartilhar e opções | Suas listas |
| Tawk | A última nota | Notas por dia | Nova nota | Gravar | Perguntar às reuniões | Pastas |
| Skan | O último documento | Documentos por dia | Vários itens | Digitalizar | Importar da galeria | Favoritos e pastas |

- Instalação nova começa no Minimal. Quem atualiza de uma versão sem modos começa no Pro.
- Trocar de modo nunca apaga dados nem ajustes: o que some da tela continua guardado.
- Recurso novo entra no Pro. Desce de modo só se quase todo mundo precisar dele sem configurar nada.
- Avisos de segurança, erros e desfazer aparecem em todos os modos.
- A troca fica em Ajustes, sempre como o primeiro item.

## Consequências

Quem conhece um modo em um app sabe usá-lo nos outros. O Nyte ganhou busca mesmo tendo poucos perfis, e no Lyst o campo de adicionar abre por um botão: o preço de todos terem o mesmo desenho. Cada tela nova é pensada e testada nos três. Os nomes gravados (`ULTRA`, `MINIMAL` e `FULL`) não mudam, para não perder a escolha de quem já usa.
