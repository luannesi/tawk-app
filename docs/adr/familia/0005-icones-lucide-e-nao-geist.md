# 0005. Ícones Lucide, e não Geist

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

O pedido era usar os ícones Geist, da Vercel, se fosse viável. A equipe da Vercel informa no fórum oficial que eles são só para interfaces da própria empresa e não têm licença aberta. Os pacotes “geist-icons” com licença MIT são cópias não oficiais e não resolvem isso.

## Decisão

Usar o [Lucide](https://lucide.dev), de licença ISC, em linha, com traço 1,5 em grade de 24 e pontas arredondadas, a 20 dp e na cor de apoio. É o desenho livre mais próximo do estilo do Geist.

- Os ícones ficam em `AppIcons`, gerado por `familia/ferramentas/gerar-icones.py`.
- O mesmo ícone sempre significa a mesma ação, em qualquer app. O uso de cada um está escrito no próprio arquivo.
- Sem ícone preenchido, colorido por categoria ou de outra coleção.

## Consequências

O pacote de ícones do Material sai dos projetos. A licença acompanha o código em `familia/licencas-terceiros.md`. Se a Vercel abrir os ícones, basta trocar os desenhos no gerador.
