# Testes

- `modules/features/src/test`: testes JVM do catálogo, contratos de módulos e filtragem.
- `app/src/test`: testes JVM do aplicativo, incluindo formatação e escaping de relatórios TXT/JSON.
- `app/src/androidTest`: testes Compose instrumentados para splash, navegação, cartões, seletor do APK Analyzer e estados de desenvolvimento.

O workflow Android CI executa os testes unitários, inicia um emulador Android API 35 para os testes instrumentados e só então valida o APK debug.
