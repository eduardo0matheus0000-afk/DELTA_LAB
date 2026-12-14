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

Execução aprovada do GitHub Actions: [49365005414](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49365005414), no commit `45c7475f8e4f19aec9d8ef2aa0509573551ba95e`.

- `testDebugUnitTest`: aprovado.
- `lintDebug`: aprovado.
- `connectedDebugAndroidTest`: 7 de 7 testes aprovados no emulador API 35.
- `assembleDebug`: aprovado.
- Verificação do APK: arquivo não vazio, integridade ZIP aprovada; `aapt` confirmou pacote `com.deltalab.app`, versão `1.0.0`, compileSdk 36 e label `DELTA LAB`.
- Configuração Android: minSdk 26, targetSdk 35, Java 17.

O build local não foi executado porque este ambiente não tem Android SDK; os resultados acima são da execução hospedada do CI.

## Artefato publicado

O workflow publicou `DELTA-LAB-MISSION-01-DEBUG` (artefato ID `16797407764`): [baixar APK debug](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49365005414/artifacts/16797407764).

## Missão 02 — reforço do APK Analyzer e CI do PR #1

A validação final do commit `bef28445cfd3896415b9246a66b5817622a9aed1` passou na [execução manual 49397429716](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49397429716):

- Testes unitários: aprovados.
- Lint (`lintDebug`): aprovado.
- Testes instrumentados (`connectedDebugAndroidTest`): 11/11 aprovados em API 35. Cobrem o contrato Android `OpenDocument` com MIME types de APK, análise de metadados e SHA-256, leitura de permissão/componentes por uma APK de teste, histórico limitado aos 20 registros e exportação TXT/JSON.
- Build (`assembleDebug`), integridade ZIP e inspeção `aapt`: aprovados; pacote `com.deltalab.app`, versão `1.0.0`, label `DELTA LAB`.
- Artefato debug publicado: [DELTA-LAB-MISSION-01-DEBUG, ID 16813850254](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49397429716/artifacts/16813850254).

A APK de fixture fornece uma permissão e componentes explícitos para a validação do parser. Uma execução intermediária revelou flutuação de foco no teste que abria o seletor externo; a verificação foi substituída pelo teste determinístico do contrato `OpenDocument` e seus MIME types, sem alterar o comportamento do botão. A execução final passou com 11/11 testes instrumentados.

### Estado do workflow e merge

As execuções automáticas [`push` 49390774587](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49390774587) e [`pull_request` 49390791409](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49390791409) para o commit testado terminaram com `action_required` e sem jobs. A execução manual do mesmo commit passou, o que indica bloqueio anterior à execução dos jobs, não uma falha do build. O workflow declara `contents: read`; nenhuma configuração de segurança foi modificada. A API negou leitura das configurações de Actions e proteção do branch (403), portanto não foi possível determinar se há uma exigência específica de aprovação. O PR continua aberto e com estado de merge `UNSTABLE`; confirme/resolva o gate do GitHub antes de considerar o merge.

## Missão 03 — validação do HEAD informado

HEAD solicitado e validado: `804d82a0c8f57fceece8fbc523dd1c76118800d2`. Comparado ao commit previamente validado `bef28445cfd3896415b9246a66b5817622a9aed1`, o diff contém apenas `DOCUMENTATION.md` e `MISSION_01_REPORT.md`; não há diferenças em código, testes, dependências ou workflow.

A [execução manual 49403883069](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49403883069), iniciada no branch do PR e confirmada no SHA completo acima, passou:

- `testDebugUnitTest`: aprovado.
- `lintDebug`: aprovado.
- `connectedDebugAndroidTest`: 11/11 testes aprovados em emulador API 35.
- `assembleDebug`: aprovado.
- Integridade ZIP e `aapt`: aprovados; `com.deltalab.app`, versão `1.0.0`, label `DELTA LAB`.
- Novo artefato `DELTA-LAB-MISSION-01-DEBUG`: [ID 16814873923](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49403883069/artifacts/16814873923).

O check `Test, lint and build debug APK` dessa execução aparece como `success` no HEAD do PR. A execução automática `pull_request` 49401311005 continua `action_required` e sem jobs; os endpoints de aprovações e deployments pendentes retornaram listas vazias. As leituras das configurações de Actions, aprovação de contribuidor e checks obrigatórios/proteção do branch retornaram 403; a consulta de rulesets também não foi permitida para este repositório privado. Assim, a causa exata da política automática e a lista de checks obrigatórios permanecem não confirmadas. Nenhuma configuração de segurança foi alterada.
