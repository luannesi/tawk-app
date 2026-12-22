# Como desenvolver

As mesmas regras valem para os quatro apps da família: Klip, Nyte, Lyst e Tawk.

## Fluxo

1. A `main` está sempre pronta para publicar. Nada entra nela sem pull request e CI verde.
2. Crie uma branch curta a partir da `main`: `feat/assunto`, `fix/assunto`, `docs/assunto` ou `chore/assunto`.
3. Abra o pull request, preencha o modelo e espere a CI.
4. Atualize o `CHANGELOG.md` e o `STATUS.md` no mesmo pull request.

## Commits

[Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/), em português, um assunto por commit:
`feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `build:`, `ci:`, `chore:`.

## Versões

- [Versionamento semântico](https://semver.org/lang/pt-BR/) em `versionName`; `versionCode` sobe 1 a cada versão.
- Para publicar: Actions › Publicar versão › Run workflow, na `main`.

## Padrão visual e modos

- Estilo da família: skill `estilo-apps-minimalista`. Cores só pelos tokens do tema, nunca fixas na tela.
- Todo app tem o modo **Minimalista** (pronto para usar) e o **Completo** (todas as opções).
- Recurso novo entra no Completo. Só vai ao Minimalista se quase todo mundo precisar dele e ele funcionar sem configuração.
- Trocar de modo nunca apaga dados nem configurações.

## Nome e ícone

- **Nome:** 4 letras, grafia alterada de uma palavra inglesa curta que lembra a função, com inicial diferente das já usadas. Família: Klip (clip), Nyte (night), Lyst (list), Tawk (talk) e Skan (scan).
- **Ícone:** fundo `#0B0B0B`, a inicial em traço claro `#D9D9D6` interrompida no meio e a linha cinza `#8A9099` na mesma posição em todos (`M34 54 H74`, em 108×108, traço 4). As linhas não se encostam.
- **Versão de uma cor:** mesmo desenho, com a linha do meio a 60%, para ícones temáticos e notificações.
- O nome visível muda, mas o identificador interno do app nunca muda depois da primeira instalação.

## Segredos

Chaves de assinatura, senhas e tokens nunca entram no repositório.
