# Testes

- `modules/features/src/test`: testes JVM do catálogo, contratos de módulos e filtragem.
- `app/src/test`: testes JVM do aplicativo, incluindo exportação TXT/JSON, escaping de strings, permissões e componentes.
- `app/src/androidTest`: testes Compose instrumentados para splash, navegação, contrato Android `OpenDocument` com MIME types de APK, análise de metadados/permissões/componentes/hash de APKs e histórico limitado aos 20 resultados mais recentes.

O workflow Android CI executa os testes unitários, inicia um emulador Android API 35 para os testes instrumentados e só então valida o APK debug.
