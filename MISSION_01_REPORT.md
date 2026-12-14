# Relatório — Missão 01

## Entrega

Projeto Android nativo em Kotlin com Jetpack Compose, Material 3, Navigation Compose, Gradle Wrapper 8.13 e três módulos Gradle: `app`, `core:designsystem` e `modules:features`. A interface inclui Splash, Dashboard, nove destinos de módulo, Research Center, Configurações e Sobre.

## Implementado

- Identidade HUD original em grafite/preto, verde-limão e verde militar, com cartões adaptados para celular.
- APK Analyzer e os seis laboratórios de engenharia identificados como em desenvolvimento; nenhuma análise ou resultado simulado.
- Pesquisa com estado explícito de estruturação, tema claro/escuro persistido e tela Sobre.
- Testes JVM de catálogo e instrumentados de navegação, componentes e preferência de tema.
- Workflow Android CI com setup de Java/SDK, testes, lint, build, validação e artefato `DELTA-LAB-MISSION-01-DEBUG`.

## Validação

Execução aprovada do GitHub Actions: [49361455880](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49361455880), no commit `088a81ee9339bada087565e224ed94eb5f25ffee`.

- `testDebugUnitTest`: aprovado.
- `lintDebug`: aprovado.
- `connectedDebugAndroidTest`: 7 de 7 testes aprovados no emulador API 35.
- `assembleDebug`: aprovado.
- Verificação do APK: arquivo não vazio, integridade ZIP aprovada; `aapt` confirmou pacote `com.deltalab.app`, versão `1.0.0`, compileSdk 36 e label `DELTA LAB`.
- Configuração Android: minSdk 26, targetSdk 35, Java 17.

O build local não foi executado porque este ambiente não tem Android SDK; os resultados acima são da execução hospedada do CI.

## Artefato publicado

O workflow publicou `DELTA-LAB-MISSION-01-DEBUG` (artefato ID `16797485323`): [baixar APK debug](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49361455880/artifacts/16797485323).
