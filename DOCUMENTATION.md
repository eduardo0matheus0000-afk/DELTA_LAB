# Documentação do DELTA LAB

## Missão 01

Aplicativo Android nativo em Kotlin, Jetpack Compose e Material 3. A navegação dá acesso ao Splash, Dashboard, APK Analyzer, Game Engineering, Aim Lab, ESP Lab, Memory Lab, Combat Lab, Weapon Lab, Research Center, Configurações e Sobre.

Os nove destinos de módulo estão definidos por contratos com IDs estáveis. O APK Analyzer seleciona APKs pelo seletor nativo e extrai nome, package, versão, SDKs, permissões, Activities, Services, Receivers, Providers, estado de exportação e hashes SHA-256 localmente; mantém os últimos 20 registros e exporta relatórios TXT/JSON. O arquivo não é instalado, executado ou enviado. Os seis laboratórios de engenharia permanecem em desenvolvimento; Research Center tem um estado de estruturação explícito, e Configurações oferece a preferência de tema escuro/claro.

## Configurações e privacidade

O tema escuro/claro é persistido localmente com SharedPreferences. A versão inicial não solicita permissões sensíveis, não contém telemetria nem comunicação de rede.

## CI

`.github/workflows/android-ci.yml` configura Java 17, libera espaço e KVM no runner, instala Android SDK Platform 36 e Build Tools 36.0.0, executa testes unitários, lint, testes instrumentados em API 35, compilação e verificação do APK. Publica `DELTA-LAB-MISSION-01-DEBUG` como artefato.

Na validação da Missão 02, o [workflow manual 49390804224](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49390804224) passou no commit `9c52492f60b20288e45b1f3b01a8c477b1e32432`: testes unitários e lint aprovados, 11/11 testes instrumentados aprovados, `assembleDebug` e integridade ZIP aprovados. `aapt` confirmou `com.deltalab.app`, versão `1.0.0` e label `DELTA LAB`; o artefato `DELTA-LAB-MISSION-01-DEBUG` foi publicado (ID `16809987491`).

O evento automático `pull_request` permanece `action_required` e não criou jobs. A execução manual do mesmo commit passou; a leitura das configurações de Actions/proteção do branch foi negada pela API (403), portanto a exigência exata de aprovação ainda precisa ser confirmada no GitHub. Nenhuma configuração de segurança foi alterada.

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
