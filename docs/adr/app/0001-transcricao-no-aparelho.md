# 0001. Transcrição no aparelho, sem guardar o áudio

**Situação:** Aceito · **Data:** 22/12/2026

## Contexto

Gravar reuniões guarda voz de outras pessoas, ocupa espaço e exige servidor para transcrever.

## Decisão

A transcrição usa o reconhecimento de voz do Android pelo microfone, com serviço em primeiro plano. Só o texto é salvo; o áudio nunca vai para arquivo.

## Consequências

Mais privacidade e nenhum custo. A qualidade depende do serviço de voz do celular, e chamadas de outros apps precisam do viva-voz.
