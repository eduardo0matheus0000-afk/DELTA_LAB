# Documentação do DELTA LAB

## Missão 01

Aplicativo Android nativo em Kotlin, Jetpack Compose e Material 3. A navegação dá acesso ao Splash, Dashboard, APK Analyzer, Game Engineering, Aim Lab, ESP Lab, Memory Lab, Combat Lab, Weapon Lab, Research Center, Configurações e Sobre.

Os nove destinos de módulo estão definidos por contratos com IDs estáveis. O APK Analyzer seleciona APKs pelo seletor nativo e extrai nome, package, versão, SDKs, permissões, Activities, Services, Receivers, Providers, estado de exportação e hashes SHA-256 localmente; mantém os últimos 20 registros e exporta relatórios TXT/JSON. O arquivo não é instalado, executado ou enviado. Os seis laboratórios de engenharia permanecem em desenvolvimento; Research Center tem um estado de estruturação explícito, e Configurações oferece a preferência de tema escuro/claro.

## Configurações e privacidade

O tema escuro/claro é persistido localmente com SharedPreferences. A versão inicial não solicita permissões sensíveis, não contém telemetria nem comunicação de rede.

## Missão 03 — Arsenal

Weapon Lab agora oferece catálogo pesquisável por categoria e favoritos, detalhes, registros de acessórios, montagem/edição/exclusão de loadouts persistidos localmente, recomendações recebidas no snapshot de dados e comparação de recuo, precisão, estabilidade e mobilidade. A interface é Compose responsiva para telas móveis. Atributos ausentes aparecem como “—”; valores são apresentados sem normalização ou interpretação que não exista na fonte.

Não há dados de armas, acessórios, atributos ou recomendações embutidos: o repositório não contém uma fonte verificável do Delta Force Mobile. Cadastros manuais exigem nome e fonte, começam como **não confirmados**, e podem ser identificados como confirmados ou desatualizados pelo usuário. A aplicação não valida independentemente essas declarações.

O snapshot local é versionado e guarda origem, fonte, URL e data por registro; loadouts e favoritos usam armazenamento local. `RemoteArsenalDataSource`, `ArsenalRepository.refreshFromRemote` e `ArsenalSyncScheduler` definem os pontos de integração, com preservação de registros locais ao incorporar snapshots remotos. Não há endpoint remoto, worker WorkManager nem notificações configurados nesta entrega; sincronização é exibida como não configurada e os dados locais continuam disponíveis offline.

Cobertura adicionada: testes unitários de codec, procedência, filtros, atributos opcionais e versionamento/sync; teste instrumentado da persistência de loadouts e favoritos; teste de navegação até a interface do Arsenal e seus editores. Resultados de validação desta branch serão registrados após CI.

## CI

`.github/workflows/android-ci.yml` configura Java 17, libera espaço e KVM no runner, instala Android SDK Platform 36 e Build Tools 36.0.0, executa testes unitários, lint, testes instrumentados em API 35, compilação e verificação do APK. Publica `DELTA-LAB-MISSION-01-DEBUG` como artefato.

Na validação final da Missão 02, o [workflow manual 49397429716](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49397429716) passou no commit `bef28445cfd3896415b9246a66b5817622a9aed1`: testes unitários e lint aprovados, 11/11 testes instrumentados aprovados, `assembleDebug` e integridade ZIP aprovados. `aapt` confirmou `com.deltalab.app`, versão `1.0.0` e label `DELTA LAB`; o artefato `DELTA-LAB-MISSION-01-DEBUG` foi publicado (ID `16813850254`). O teste de seleção verifica o contrato Android `OpenDocument` e os MIME types configurados sem abrir UI externa.

O evento automático `pull_request` permanece `action_required` e não criou jobs. A execução manual do mesmo commit passou; a leitura das configurações de Actions/proteção do branch foi negada pela API (403), portanto a exigência exata de aprovação ainda precisa ser confirmada no GitHub. Nenhuma configuração de segurança foi alterada.

Na Missão 03, o HEAD `804d82a0c8f57fceece8fbc523dd1c76118800d2` foi validado diretamente pela [execução manual 49403883069](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49403883069): testes unitários, lint, 11/11 instrumentados em API 35, `assembleDebug`, integridade ZIP e inspeção `aapt` passaram. O artefato foi publicado (ID `16814873923`). O diff desde `bef28445cfd3896415b9246a66b5817622a9aed1` contém apenas atualizações de `DOCUMENTATION.md` e `MISSION_01_REPORT.md`, sem diferenças de código.

## Versões da toolchain

| Componente | Versão |
|---|---:|
| Android Gradle Plugin | 8.13.2 |
| Gradle Wrapper | 8.13 |
| Kotlin | 2.2.20 |
| Compose BOM | 2025.10.00 |
| Navigation Compose | 2.9.5 |
| Android compile/target SDK | 36 / 35 |
| Android minimum SDK | 26 |
| Java | 17 |
