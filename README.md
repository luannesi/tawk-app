# Snowflakes

Bloco de notas para reuniões no Android, com IA, inspirado no Granola.

## O que faz

- **Transcrição no aparelho**: transcreve pelo microfone com o reconhecimento de voz do Android, sem bot na chamada. O áudio nunca é gravado em arquivo, só o texto.
- **Notas com IA**: você escreve notas soltas durante a reunião e o Claude junta tudo com a transcrição em notas organizadas (resumo, decisões, próximos passos com responsáveis).
- **Templates**: Geral, 1:1, Vendas/Discovery, Entrevista e Standup, editáveis, além dos seus.
- **Chat**: pergunte sobre uma reunião, sobre uma pasta inteira ou sobre todas as reuniões.
- **Recipes**: atalhos prontos (e-mail de follow-up, itens de ação, mensagem para o Slack, feedback de coaching...).
- **Busca** em títulos, notas, transcrições e participantes.
- **Pastas** para agrupar por projeto, cliente ou time, com chat da pasta.
- **Calendário**: mostra as próximas reuniões do calendário do aparelho (Google, Outlook) e cria a nota com título e participantes.
- **Compartilhar** notas (com ou sem transcrição) para Slack, Notion, e-mail ou qualquer app, ou copiar em Markdown.

## Como usar

1. Baixe o APK do último build em *Actions › Android build › snowflakes-debug-apk*, ou compile com `./gradlew assembleDebug`.
2. Toque em **Nova nota**, depois em **Transcrever**.
3. Ao final, toque em **Enviar para o Claude**: o app Claude abre com suas notas, a transcrição e o template, e usa o seu plano. Copie a resposta e toque em **Colar resposta** para guardar as notas no app.
4. Opcional: com uma chave da API da Anthropic (console.anthropic.com) em **Configurações**, as notas e o chat são gerados dentro do app.

## Limites conhecidos

- O Android não deixa um app capturar o áudio de outras chamadas (Meet, Zoom, Teams). A transcrição usa o microfone: em chamadas, use o viva-voz.
- No Android 13+, a transcrição é contínua: o app mantém o microfone aberto e passa o áudio direto ao reconhecimento de voz, sem bipes. Em versões mais antigas (ou se o serviço de voz não aceitar esse modo), ela funciona em ciclos e o app silencia os sons de mídia, sistema e notificação enquanto transcreve.
- A qualidade depende do serviço de voz instalado (normalmente o do Google). Para funcionar offline, baixe o pacote de português em *Configurações do Android › Reconhecimento de voz*.

## Tecnologia

Kotlin, Jetpack Compose (Material 3), Room, DataStore, Navigation Compose e o SDK oficial `anthropic-java` com o modelo `claude-opus-5-5`.
