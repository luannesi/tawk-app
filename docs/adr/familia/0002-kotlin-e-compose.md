# 0002. Kotlin e Jetpack Compose em todos os apps

**Situação:** Aceito · **Data:** 23/12/2026

## Contexto

Klip e Skan eram em Java, com telas montadas à mão; Nyte, Lyst e Tawk, em Kotlin com Compose. Cada mudança visual precisava ser feita de duas formas e os apps acabavam diferentes.

## Decisão

Todos usam Kotlin e Jetpack Compose, com o mesmo Gradle e o mesmo catálogo de versões (`gradle/libs.versions.toml`). Código novo não entra em Java.

Na migração, o que já está gravado no celular (identificador do app, banco de dados, preferências e arquivos) continua com o mesmo formato.

## Consequências

Os apps em Java ficam maiores, pois passam a levar o Compose. Em troca, tela, componente e correção servem para todos. As versões são atualizadas juntas, nunca em um app só.
