# Documentação do DELTA LAB

## Missão 01

Aplicativo Android nativo em Kotlin, Jetpack Compose e Material 3. A navegação dá acesso ao Dashboard, APK Analyzer, Game Engineering, Aim Lab, ESP Lab, Memory Lab, Combat Lab, Weapon Lab, Research Center, Configurações e Sobre.

O Dashboard informa a versão real do APK, o número de módulos disponíveis e que métricas de desempenho do aparelho não estão disponíveis. Não apresenta dados fictícios. APK Analyzer permite selecionar um arquivo pelo seletor nativo do Android; a leitura/análise do pacote será entregue na Missão 02. Os outros módulos são estruturas iniciais marcadas como em desenvolvimento.

## Configurações e privacidade

O tema escuro/claro é persistido localmente com SharedPreferences. Informações básicas de dispositivo são lidas das APIs públicas do Android sem solicitar permissões. A versão inicial não contém telemetria nem comunicação de rede. A seleção de APK concede acesso somente ao URI escolhido pelo usuário.

## CI

`.github/workflows/android.yml` executa testes unitários, lint e compilação de APK debug em push e pull request. O arquivo APK é publicado por 30 dias como artefato da execução.

## Versões da toolchain

| Componente | Versão |
|---|---:|
| Android Gradle Plugin | 8.13.2 |
| Gradle Wrapper | 8.13 |
| Kotlin | 2.2.21 |
| Compose BOM | 2025.10.00 |
| Navigation Compose | 2.9.5 |
| Android compile/target SDK | 35 |
| Android minimum SDK | 23 |
| Java | 17 |
