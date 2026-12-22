# Como desenvolver

As mesmas regras valem para os quatro apps da família: Vexo, Crepúsculo, Listas e Snowflakes.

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

## Segredos

Chaves de assinatura, senhas e tokens nunca entram no repositório.
