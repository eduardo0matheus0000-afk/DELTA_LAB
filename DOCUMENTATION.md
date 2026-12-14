# Documentação do DELTA LAB

## Missão 01

Aplicativo Android nativo em Kotlin, Jetpack Compose e Material 3. A navegação dá acesso ao Splash, Dashboard, APK Analyzer, Game Engineering, Aim Lab, ESP Lab, Memory Lab, Combat Lab, Weapon Lab, Research Center, Configurações e Sobre.

Os nove destinos de módulo estão definidos por contratos com IDs estáveis. O APK Analyzer seleciona APKs pelo seletor nativo e extrai nome, package, versão, SDKs, permissões, Activities, Services, Receivers, Providers, estado de exportação e hashes SHA-256 localmente; mantém os últimos 20 registros e exporta relatórios TXT/JSON. O arquivo não é instalado, executado ou enviado. Os seis laboratórios de engenharia permanecem em desenvolvimento; Research Center tem um estado de estruturação explícito, e Configurações oferece a preferência de tema escuro/claro.

## Configurações e privacidade

O tema escuro/claro é persistido localmente com SharedPreferences. A versão inicial não solicita permissões sensíveis, não contém telemetria nem comunicação de rede.

## CI

`.github/workflows/android-ci.yml` configura Java 17, libera espaço e KVM no runner, instala Android SDK Platform 36 e Build Tools 36.0.0, executa testes unitários, sete testes instrumentados em API 35, lint, compilação e verificação do APK. Publica `DELTA-LAB-MISSION-01-DEBUG` como artefato em push e pull request. A [execução aprovada](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49365005414) gerou e verificou o APK.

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
