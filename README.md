# DELTA LAB

Aplicativo Android nativo independente para pesquisa e engenharia em projetos próprios ou ambientes autorizados. O projeto usa Kotlin, Jetpack Compose, identidade HUD e nove destinos de módulo. O APK Analyzer inspeciona arquivos locais sem instalar, executar ou enviar o APK. Weapon Lab oferece organização de catálogo e loadouts com armazenamento local e procedência explícita; dados do jogo não são inventados e ainda dependem de fonte externa verificada.

## Requisitos

- Android Studio compatível com Android Gradle Plugin 8.13.2
- JDK 17
- Android SDK Platform 36 e Build Tools 36.0.0 instalados pelo SDK Manager
- Android 8.0 (API 26) ou superior para instalação; compileSdk 36 e targetSdk 35

## Compilar e instalar

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew lintDebug assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

O workflow **Android CI** instala Java e Android SDK, executa testes unitários e instrumentados, lint, build e verificação do APK. Publica `DELTA-LAB-MISSION-01-DEBUG` como artefato em pushes e pull requests. A validação bem-sucedida da Missão 01 está registrada no [relatório](MISSION_01_REPORT.md).

Consulte [documentação geral](DOCUMENTATION.md), [guia de build](docs/BUILD_GUIDE.md), [arquitetura](docs/ARCHITECTURE.md), [histórico](docs/CHANGELOG.md) e [estratégia de testes](tests/README.md).
