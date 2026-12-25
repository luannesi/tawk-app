# 0008. Identidade, assinatura e versão de teste

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

O Android só atualiza um app com o mesmo identificador e a mesma chave. Trocar qualquer um dos dois obriga a desinstalar e perder os dados.

## Decisão

- O `applicationId` nunca muda depois da primeira instalação.
- A versão publicada usa uma chave fixa, guardada fora do Git e nos *secrets* do GitHub (`docs/assinatura-apk.md`).
- A versão de teste tem identificador terminado em `.teste` e uma chave própria, que fica no repositório e não protege nada. Ela instala ao lado da versão normal e uma atualiza a outra.
- `versionName` segue o versionamento semântico; `versionCode` sobe 1 a cada versão.

## Consequências

Dá para testar um pull request no celular sem tocar no app em uso. Os dados não passam de uma versão para a outra.

**Mudança em 25/12/2026:** a versão de teste usa o mesmo nome e o mesmo ícone da normal. Enquanto só ela é usada, o "teste" no nome atrapalhava. Com as duas instaladas, a versão em Ajustes ou em Informações do app diz qual é qual.
