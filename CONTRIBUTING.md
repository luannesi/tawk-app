# Como desenvolver

Siga as especificações de [luannesi/software-specs](https://github.com/luannesi/software-specs). Elas valem para todo software; este arquivo traz só o que é próprio dos apps.

As mesmas regras valem para os cinco apps da família: Klip, Nyte, Lyst, Tawk e Skan.

## Fluxo

1. A `main` está sempre pronta para publicar. Nada entra nela sem pull request e CI verde.
2. Crie uma branch curta a partir da `main`: `feat/assunto`, `fix/assunto`, `docs/assunto` ou `chore/assunto`.
3. Abra o pull request, preencha o modelo e espere a CI.
4. Atualize o `CHANGELOG.md` e o `situacao-projeto.md` no mesmo pull request. Se uma decisão mudou, inclua o ADR.
5. Teste no celular pelo release **teste**, que a CI atualiza a cada pull request.

## Nomes de arquivos

Minúsculas, sem acento, 2 a 5 palavras separadas por hífen: `assinatura-apk.md`. Arquivo que congela um momento leva a data na frente: `2026-12-23_SKAN_relatorio-teste_v01.pdf`. Só escapam os nomes exigidos por uma linguagem ou ferramenta. A CI confere com `python3 ferramentas/conferir-nomes.py` ([0012](docs/adr/familia/0012-especificacoes-e-nomes.md)).

## Commits

O autor do commit é o Luan (`Luan Nesi <10261330+luannesi@users.noreply.github.com>`), e o Claude entra como coautor, na última linha da mensagem: `Co-Authored-By: Claude <noreply@anthropic.com>`.

[Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/), em português, um assunto por commit:
`feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `build:`, `ci:`, `chore:`.

## Comandos

```bash
./gradlew ktlintFormat          # arruma o estilo do código
./gradlew testDebugUnitTest     # testes; imagens das telas em app/build/screenshots
./gradlew :app:assemblePrevia   # versão de teste, que instala ao lado da normal
```

## Decisões

- Da família: [docs/adr/familia](docs/adr/familia/README.md)
- Deste app: [docs/adr/app](docs/adr/app/README.md)

## Base da família

`familia/` traz tema, componentes, ícones e modos, e é igual em todos os repositórios. Para mudar algo nela:

1. Faça a mudança em um app, suba `familia/versao-base.txt` e rode `ferramentas/base-familia.sh somar`.
2. Com a CI verde, leve para os outros: `ferramentas/base-familia.sh copiar ../outro-app`.
3. Abra um pull request em cada um.

Antes de criar um componente no app, veja se ele já existe em `familia`. Se servir para dois apps, o lugar dele é lá.

## Telas novas

- Funciona nos três modos e nos temas claro e escuro.
- Usa só cores, textos, espaços e ícones de `familia`.
- Tem estado vazio, erro e carregando, quando fizer sentido.
- Tem um só botão primário, e todo ícone sozinho tem descrição.

## Segredos

Chaves de assinatura, senhas e tokens nunca entram no repositório. A única exceção é a chave de teste em
`familia/chave-de-teste`, que não protege nada.
