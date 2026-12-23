# 0006. Um só estilo visual e os mesmos padrões de uso

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

Mesmo com as cores iguais, os apps divergiam em detalhes: “Ajustes” e “Configurações”, janela ou tela própria, margens e tamanhos de texto.

## Decisão

O estilo é o da skill `estilo-apps-minimalista`: base neutra, um destaque azul, claro e escuro, sem gradiente, brilho ou sombra em cartões. Na prática:

- Cores, textos, espaços e raios só pelo módulo `familia`. Nenhuma cor fixa nas telas.
- Um botão primário por tela, na zona do polegar. Áreas de toque de 48 dp.
- Texto: 24 título, 22 valor, 15 corpo, 13 apoio, 12 legenda. Pesos 400 e 500.
- “Ajustes” é sempre uma tela, aberta pela engrenagem no canto superior direito, com modo primeiro e aparência em seguida.
- Excluir oferece **Desfazer**. Janela de confirmação só quando não há volta.
- Tela vazia diz o que é e o que fazer. Erro diz como resolver, sem culpar a pessoa.
- Cor nunca é o único sinal, e todo ícone sozinho tem descrição para leitor de tela.

## Consequências

Uma tela que precise fugir disso exige um ADR próprio. O tema por cores do sistema continua existindo só no Nyte, como opção do Avançado.
