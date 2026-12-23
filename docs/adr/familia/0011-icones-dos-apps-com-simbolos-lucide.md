# 0011. Ícones dos apps com símbolos Lucide

**Situação:** Aceito · **Data:** 23/12/2026

Substitui a parte de ícones de [0007](0007-nomes-e-icones-dos-apps.md).

## Contexto

O ícone com a inicial e a linha cinza identificava a família, mas não dizia o que cada app faz. Dentro dos apps, a interface passou a usar o Lucide ([0005](0005-icones-lucide-e-nao-geist.md)). Foram comparadas seis opções, três com símbolos Lucide e três desenhos novos.

## Decisão

Cada app usa um símbolo do Lucide que lembra a função, todos com a mesma regra: uma só cor (`#D9D9D6`), fundo `#0B0B0B`, traço 1,9 na grade de 24, pontas arredondadas e metade do tamanho do ícone. Sem segunda cor nem detalhe extra.

| App | Símbolo | Por quê |
|---|---|---|
| Klip | `bookmark` | guardar para depois |
| Nyte | `moon` | noite |
| Lyst | `list` | lista |
| Tawk | `audio-lines` | voz |
| Skan | `scan` | enquadrar e digitalizar |

Os arquivos são gerados por `familia/ferramentas/gerar_icone_do_app.py`. A versão de uma cor, para ícones temáticos e notificações, usa o mesmo desenho.

## Consequências

Cada app é reconhecido pela função e a família, pelo traço e pelo fundo. App novo: escolher um símbolo do Lucide que ainda não esteja em uso e acrescentar no gerador.
