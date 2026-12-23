# Assinatura

O Android só atualiza um app por cima do instalado se os dois tiverem a mesma chave. Por isso as versões
publicadas usam uma chave fixa, guardada por você e nos *secrets* do GitHub, nunca no repositório.

## Configurar (uma vez)

1. Crie a chave no seu computador (precisa do Java):
   `keytool -genkeypair -keystore tawk.jks -alias tawk -keyalg RSA -keysize 4096 -validity 10000`
2. Guarde o arquivo `.jks` e a senha em local seguro, com cópia. Sem eles, não há como atualizar o app instalado.
3. Gere o texto da chave: `base64 -w0 tawk.jks` (no macOS, `base64 -i tawk.jks`).
4. No GitHub, em Settings › Secrets and variables › Actions, crie:

| Secret | Valor |
|---|---|
| `SIGNING_KEYSTORE_BASE64` | o texto do passo 3 |
| `SIGNING_STORE_PASSWORD` | a senha do arquivo |
| `SIGNING_KEY_ALIAS` | `tawk` |
| `SIGNING_KEY_PASSWORD` | a senha da chave (a mesma, se você não definiu outra) |

## O que muda para quem já instalou

As versões anteriores usavam uma chave de teste. A primeira versão com a chave fixa exige desinstalar a antiga, o que apaga os dados do app: antes disso, compartilhe ou copie o que quiser guardar. Dali em diante, as atualizações entram por cima.

A versão de teste usa outra chave e outro identificador: instala ao lado da publicada e não a atualiza ([0008](adr/familia/0008-identidade-assinatura-e-versao-de-teste.md)).
