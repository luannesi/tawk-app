# 0014. Enviar de um app para outro

**Situação:** Aceito · **Data:** 24/12/2026

## Contexto

Um print com uma lista de compras, os próximos passos de uma reunião, um documento digitalizado: o que nasce em um app costuma ser útil em outro. Unir tudo em um só app custaria a rapidez de cada um.

## Decisão

- Compartilhar abre a janela `SendTo`, da base comum: primeiro os apps da família instalados, cada um com o que faz, e no fim os outros do celular.
- O envio usa o Compartilhar do Android (`ACTION_SEND`). Nenhum app lê os dados do outro nem precisa de permissão nova.
- Cada app cuida do que recebe: o Klip guarda, o Lyst pergunta em qual lista pôr, o Tawk cria uma nota e o Skan cria um documento.
- Um arquivo que o destino não abre vai como texto, se houver texto reconhecido nele.

## Consequências

Funciona sem conta e sem internet. O que foi enviado é uma cópia: mudar no destino não muda na origem. App novo que receba algo entra na lista `FamilyApp` e no manifesto da base.
