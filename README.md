# Tawk

Bloco de notas para reuniões no Android, com IA, inspirado no Granola.

## O que faz

- **Transcrição no aparelho**: transcreve pelo microfone com o reconhecimento de voz do Android, sem bot na chamada. O áudio nunca é gravado em arquivo, só o texto.
- **Momentos importantes**: um toque durante a gravação, no app ou na notificação, marca o que está sendo dito. A transcrição destaca e a IA dá prioridade.
- **Notas com IA**: você escreve notas soltas durante a reunião e o Claude junta tudo com a transcrição em notas organizadas (resumo, decisões, próximos passos com responsáveis).
- **Modelos de nota**: Geral, 1:1, Vendas/Discovery, Entrevista e Standup, editáveis, além dos seus.
- **Chat**: pergunte sobre uma reunião, sobre uma pasta inteira ou sobre todas as reuniões.
- **Recipes**: atalhos prontos (e-mail de follow-up, itens de ação, mensagem para o Slack, feedback de coaching...).
- **Busca** em títulos, notas, transcrições e participantes.
- **Pastas** para agrupar por projeto, cliente ou time, com chat da pasta.
- **Calendário**: mostra as próximas reuniões do calendário do aparelho (Google, Outlook) e cria a nota com título e participantes.
- **Compartilhar** notas (com ou sem transcrição) para Slack, Notion, e-mail ou qualquer app, ou copiar em Markdown.

## Modos de uso

Instalação nova começa no **Minimal**. A troca fica em Ajustes e não apaga nada.

| | Zen | Minimal | Pro |
|---|---|---|---|
| Tela inicial | A última nota | Busca e notas por dia | Mais pastas e próximas reuniões |
| Botões | Gravar | Nova nota e Gravar | Nova nota e Gravar |
| No topo | Ajustes | Ajustes | Perguntar às reuniões e Ajustes |
| Nota | Só o texto transcrito | Notas e transcrição | Mais chat, participantes e pastas |
| Notas com IA | Não | Pelo app Claude, modelo Geral | Escolha do modelo e chave da API opcional |

O widget **Gravar reunião** e o aviso na hora da reunião funcionam em todos os modos. Com a gravação em andamento, o símbolo do widget fica cheio e um toque para. O aviso só pergunta: a transcrição começa quando você toca em Gravar.

## Instalar

Baixe o APK em *Releases*, abra no Android e permita instalar de fontes desconhecidas.

## Como usar

1. Toque em **Nova nota**, depois em **Transcrever**.
2. Ao final, toque em **Enviar para o Claude**: o app Claude abre com suas notas, a transcrição e o modelo de nota, e usa o seu plano. Copie a resposta e toque em **Colar resposta** para guardar as notas no app.
3. Opcional, no Pro: com uma chave da API da Anthropic (console.anthropic.com) em **Ajustes**, as notas e o chat são gerados dentro do app.

## Limites conhecidos

- O Android não deixa um app capturar o áudio de outras chamadas (Meet, Zoom, Teams). A transcrição usa o microfone: em chamadas, use o viva-voz.
- No Android 13+, a transcrição é contínua: o app mantém o microfone aberto e passa o áudio direto ao reconhecimento de voz, sem bipes. Em versões mais antigas (ou se o serviço de voz não aceitar esse modo), ela funciona em ciclos e o app silencia os sons de mídia, sistema e notificação enquanto transcreve.
- A qualidade depende do serviço de voz instalado (normalmente o do Google). Para funcionar offline, baixe o pacote de português em *Configurações do Android › Reconhecimento de voz*.

## Tecnologia

Kotlin, Jetpack Compose (Material 3), Room, DataStore, Navigation Compose e o SDK oficial `anthropic-java` com o modelo `claude-opus-5-5`.

## Desenvolvimento

JDK 21 e Android SDK. Kotlin e Jetpack Compose, com a mesma base dos outros apps da família.

```bash
./gradlew ktlintCheck testDebugUnitTest   # estilo e testes; imagens das telas em app/build/screenshots
./gradlew :app:assemblePrevia              # versão de teste, que instala ao lado da normal
```

Para testar no celular sem compilar, baixe o APK em *Releases* › **Versão de teste**.

## Documentação

- [Decisões da família](docs/adr/familia/README.md) e [decisões deste app](docs/adr/app/README.md)
- [CONTRIBUTING.md](CONTRIBUTING.md): fluxo, commits, telas novas e base comum
- [situacao-projeto.md](situacao-projeto.md): situação e pendências
- [CHANGELOG.md](CHANGELOG.md): o que mudou em cada versão
- [docs/assinatura-apk.md](docs/assinatura-apk.md): chave de assinatura e publicação

## Autoria

Luan Nesi, com o Claude (Anthropic) como coautor.
