# Guia de build

## Requisitos

- JDK 17
- Android SDK Platform 36 e Build Tools 36.0.0
- Android 8.0 (API 26) ou superior (targetSdk 35)
- Gradle Wrapper incluído neste repositório

## Comandos

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew lintDebug
./gradlew assembleDebug
```

O APK debug é gerado em `app/build/outputs/apk/debug/app-debug.apk`. Para compilar localmente, configure `ANDROID_HOME` ou `ANDROID_SDK_ROOT` para o SDK instalado. O CI instala Java e Android SDK automaticamente. A [validação bem-sucedida da Missão 01](https://github.com/eduardo0matheus0000-afk/DELTA_LAB/actions/runs/49361455880) executou testes, lint, build e verificação do APK.
