# 0015. Cópia no GitHub

**Situação:** Aceito · **Data:** 24/12/2026

## Contexto

Os dados ficam só no celular. Perdê-lo ou desinstalar o app apagava as notas do Tawk e os documentos do Skan.

## Decisão

- A cópia vai para um repositório privado da própria pessoa, com uma chave limitada a ele. O app recusa repositório público.
- **Um repositório por app:** `klip-data`, `lyst-data`, `tawk-data` e `skan-data`. O convite do Lyst leva a chave do repositório dele; em um só lugar, o convidado leria também o resto.
- Vem desligada. O código e a tela são os mesmos nos apps (`RepoCopy` e `RepoCopyPage`, na base).
- A cópia vai só do celular para o repositório: envia o que mudou e tira o que foi excluído. Se o arquivo foi mudado no GitHub, vale o do celular.
- A chave fica só no celular, fora do backup do Android.

O Klip e o Lyst sincronizam nos dois sentidos e continuam com código próprio. O Nyte não tem dados a copiar nem acesso à internet.

## Consequências

O histórico do GitHub guarda as versões antigas, inclusive do que foi excluído: apagar de vez exige apagar o repositório. Arquivos acima de 40 MB ficam de fora.
