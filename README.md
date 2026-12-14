# DELTA LAB

Aplicativo Android nativo independente para pesquisa e simulação em ambientes próprios ou autorizados. A Missão 01 estabelece a identidade visual, navegação e estrutura dos módulos; recursos ainda não implementados são identificados claramente na interface.

## Requisitos

- Android Studio compatível com Android Gradle Plugin 8.13.2
- JDK 17
- Android SDK Platform 35 e Build Tools instalados pelo SDK Manager

## Compilar e instalar

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

O workflow **Android CI** também compila o APK em cada push e pull request e publica `delta-lab-debug-apk` como artefato para download.

Consulte [BUILD_GUIDE.md](BUILD_GUIDE.md), [DOCUMENTATION.md](DOCUMENTATION.md), [ARCHITECTURE.md](ARCHITECTURE.md) e [CHANGELOG.md](CHANGELOG.md).
