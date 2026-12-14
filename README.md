# DELTA LAB

Aplicativo Android nativo independente para pesquisa e engenharia em projetos próprios ou ambientes autorizados. A Missão 01 estabelece o projeto Kotlin, identidade HUD, navegação funcional e nove destinos de módulo. Recursos ainda não implementados são identificados claramente; nenhuma análise ou resultado é simulado.

## Requisitos

- Android Studio compatível com Android Gradle Plugin 8.13.2
- JDK 17
- Android SDK Platform 36 e Build Tools 36.0.0 instalados pelo SDK Manager

## Compilar e instalar

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew lintDebug assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

O workflow **Android CI** instala Java e Android SDK, executa testes unitários e instrumentados, lint, build e verificação do APK. Publica `DELTA-LAB-MISSION-01-DEBUG` como artefato em pushes e pull requests.

Consulte [documentação geral](DOCUMENTATION.md), [guia de build](docs/BUILD_GUIDE.md), [arquitetura](docs/ARCHITECTURE.md), [histórico](docs/CHANGELOG.md) e [estratégia de testes](tests/README.md).
