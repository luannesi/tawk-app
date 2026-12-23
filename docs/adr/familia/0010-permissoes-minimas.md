# 0010. Permissões mínimas e dados no aparelho

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

Um app de banco apontou o Klip como ameaça. A causa provável era o serviço de Acessibilidade em um app instalado fora da loja.

## Decisão

- Só pedir permissão no momento em que ela é usada, dizendo para quê.
- **Não usar Acessibilidade.** Exceção só com ADR próprio do app, desligada por padrão e nunca necessária para a função principal.
- Dados ficam no aparelho. O que sai do celular depende de a pessoa configurar ou pedir.
- Sem estatísticas de uso, anúncios ou conta obrigatória. Tokens e chaves ficam só no aparelho e nunca no Git.

## Consequências

Alguns recursos ficam menos automáticos, como a coleta do Klip, que passou a ser pelo Compartilhar. O Nyte ainda tem Acessibilidade opcional; o ADR dele registra a decisão pendente.
