# Changelog

Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e [versionamento semântico](https://semver.org/lang/pt-BR/).

## [0.12.3] - 2026-12-25

### Alterado
- O nome do app não tem mais "teste".

## [0.12.2] - 2026-12-24

### Alterado
- Durante a gravação, o toque no widget para e salva a nota, sem abrir o app.

### Corrigido
- A frase que ainda estava sendo dita ao parar a gravação não se perde mais.

## [0.12.1] - 2026-12-24

### Alterado
- Nome sugerido para o repositório de dados: `tawk-data`.

## [0.12.0] - 2026-12-24

### Adicionado
- **Cópia no GitHub**, desligada por padrão: cada nota vira um arquivo em um repositório privado seu, atualizado a cada mudança.
- Restaurar as notas do repositório em um celular novo.

## [0.11.0] - 2026-12-24

### Alterado
- Novo símbolo do widget: `circle-dot`. Fica cheio enquanto grava, e o toque abre a nota em andamento.

## [0.10.0] - 2026-12-24

### Adicionado
- **Enviar para:** compartilhar mostra primeiro os apps da família instalados. Para o Lyst vão só os próximos passos.
- Texto mandado por outro app vira uma nota nova.

## [0.9.0] - 2026-12-24

### Adicionado
- **Marcar momento importante** durante a gravação, no app e na notificação. A transcrição destaca o toque e o que foi dito em volta.
- O pedido de notas à IA dá prioridade aos momentos marcados.

## [0.8.0] - 2026-12-23

### Adicionado
- Na hora de cada reunião do calendário, um aviso pergunta se é para gravar. Tocar em **Gravar** abre a nota da reunião e já começa a transcrever. Liga e desliga em Ajustes.
- Widget **Gravar reunião**: um toque e a transcrição começa.
- A busca fica na tela inicial e mostra o trecho em que a palavra aparece.
- Pro: pastas funcionam como filtro.

### Alterado
- A tela inicial tem o mesmo desenho em todos os apps da família: busca no topo, lista no meio e dois botões no fim ([ADR 0004](docs/adr/familia/0004-tres-modos-de-uso.md)).
- Notas agrupadas por dia.

### Corrigido
- Trocar de modo e voltar logo em seguida não perde mais a escolha.
- Uma reunião que se repete toda semana ganha uma nota por dia, em vez de reabrir a da semana anterior.

## [0.7.0] - 2026-12-23

### Alterado
- Modos com nomes novos: **Zen**, **Minimal** e **Pro**. Cada um tem agora uma estrutura própria, igual em todos os apps da família ([ADR 0004](docs/adr/familia/0004-tres-modos-de-uso.md)).
- Zen: a última nota em foco e um botão que já começa a transcrever.
- Minimal e Pro: busca no topo da lista, e "Gravar" e "Nova nota" no fim da tela.
- Pro: pastas em uma linha abaixo da busca, e perguntar às reuniões vira um ícone no topo.
- Arquivos do repositório renomeados pelo guia de nomenclatura, com conferência na CI ([ADR 0012](docs/adr/familia/0012-especificacoes-e-nomes.md)).

## [0.6.0] - 2026-12-23

### Adicionado
- Modo **Ultra minimalista**: um toque no microfone já começa a transcrever, e o texto fica pronto para compartilhar.
- Escolha de tema: sistema, claro ou escuro.

### Alterado
- Novo ícone: as ondas de áudio do Lucide, em uma só cor, no padrão novo da família.
- Mesma base dos outros apps da família: tema, componentes, ícones Lucide em linha e tela **Ajustes** ([ADRs](docs/adr/familia/README.md)).
- O modo Completo agora se chama **Avançado**. Quem já o usava continua nele.
- "Configurações" passa a ser **Ajustes** e salva cada escolha na hora, sem botão Salvar.
- As abas da nota viraram filtros, no mesmo desenho dos outros apps, e "templates" passam a se chamar modelos de nota.

## [0.5.0] - 2026-12-22

### Adicionado
- Modos **Minimalista** e **Completo**, em Configurações. Instalação nova começa no Minimalista; quem atualiza continua no Completo.
- Minimalista: lista de notas, transcrição e envio para o app Claude com o template Geral, sem calendário, pastas, chat ou chave da API.
- Primeiros testes automáticos: prompts, compartilhamento e telas.

### Alterado
- Novo ícone: a letra "T" em traço claro com a linha cinza da família no meio, com versão de uma cor para ícones temáticos.
- O app passa a se chamar **Tawk** (antes, Snowflakes). O identificador interno não muda.
- O APK para instalar passa a sair em "Publicar versão", assinado com a chave fixa, e não mais a cada envio de código.
- Estrutura do repositório igual à dos outros apps da família.

## [0.4.1] - 2026-12-22

Versão anterior à padronização. O histórico está nos releases build-3 a build-7.
