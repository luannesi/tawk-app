# 0004. Três modos de uso em todos os apps

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

Os apps tinham dois modos, Minimalista e Completo. Faltava um só com o essencial.

## Decisão

Todo app tem três modos, nesta ordem:

| Modo | O que mostra |
|---|---|
| **Ultra minimalista** | Só a função principal. Nenhuma escolha além do modo e do que é indispensável para funcionar |
| **Minimalista** | O uso do dia a dia, já configurado |
| **Avançado** | Todas as opções |

- Instalação nova começa no Minimalista. Quem já usava o Completo passa para o Avançado, que é o mesmo modo com outro nome.
- Trocar de modo nunca apaga dados nem ajustes: o que some da tela continua guardado.
- Recurso novo entra no Avançado. Desce de modo só se quase todo mundo precisar dele sem configurar nada.
- Avisos de segurança, erros e desfazer aparecem em todos os modos.
- A troca fica em Ajustes, sempre como o primeiro item.

## Consequências

Cada tela nova é pensada e testada nos três modos. Os nomes gravados (`MINIMAL` e `FULL`) não mudam, para não perder a escolha de quem já usa.
