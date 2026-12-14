# Arquitetura

DELTA LAB começa com um único módulo Gradle Android para manter a instalação e integração simples. Os limites lógicos são organizados por pacote dentro de `app/src/main/java/com/deltalab/app`:

- `core/design`: paleta e tema Material 3 DELTA LAB.
- `core/navigation`: host de navegação, destinos e telas da aplicação.
- `modules`: catálogo tipado de módulos e estado de disponibilidade.
- `MainActivity`: inicialização Compose e persistência de preferência.

Cada módulo é definido pelo `ModuleCatalog`, com rota, nome, ícone, estado e seções planejadas. A disponibilidade exibida vem de um estado explícito (`AVAILABLE`/`IN_DEVELOPMENT`), permitindo a implementação incremental sem telas que aparentem estar completas.

## Persistência e contratos

SharedPreferences guarda a preferência do tema. Nenhuma base Room foi introduzida porque a Missão 01 não implementa dados estruturados duráveis nem histórico funcional. O seletor Android fornece URI de APK com permissão de leitura pontual; análise e persistência do histórico pertencem à Missão 02.

## Dependências principais

Kotlin, Android Gradle Plugin, Compose BOM, Material 3, Activity Compose e Navigation Compose. Versões estão centralizadas em `gradle/libs.versions.toml`.
