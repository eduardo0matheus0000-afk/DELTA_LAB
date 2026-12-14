# Guia de build

## Requisitos

- JDK 17
- Android SDK Platform 35 e Build Tools 35.0.0
- Gradle Wrapper incluído neste repositório

## Comandos

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew lintDebug
./gradlew assembleDebug
```

O APK debug é gerado em `app/build/outputs/apk/debug/app-debug.apk`. Para compilar localmente, configure `ANDROID_HOME` ou `ANDROID_SDK_ROOT` para o SDK instalado. O CI instala Java e Android SDK automaticamente.
