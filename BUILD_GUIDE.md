# Guia de compilação

## Requisitos

- JDK 17
- Android SDK Platform 35
- Android Build Tools 35.x
- Gradle Wrapper incluído (`./gradlew`)

No Android Studio, abra a pasta do repositório e aceite a instalação dos componentes SDK solicitados. Não é necessário configurar credenciais ou permissões especiais.

## Verificação local

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

APK instalável:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Instalação com um dispositivo conectado e depuração USB autorizada:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

Em cada push e pull request, `Android CI` configura Java 17 e Android SDK, executa testes, lint e `assembleDebug`, e disponibiliza o APK no artefato `delta-lab-debug-apk`.
