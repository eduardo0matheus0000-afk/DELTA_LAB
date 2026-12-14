# Arquitetura

## Módulos Gradle

- `:app`: atividade Android, navegação Compose, dashboard, APK Analyzer, Arsenal, pesquisa, configurações e sobre.
- `:core:designsystem`: paleta DELTA LAB, tema Material 3 e componentes HUD reutilizáveis.
- `:modules:features`: catálogo com nove contratos de destino, metadados tipados e estados de disponibilidade.

O catálogo fornece IDs estáveis, título, resumo, ícone e estado para cada destino. O APK Analyzer é uma tela específica: usa o seletor Android, lê metadados de APK sem executar ou instalar o arquivo, calcula hashes, registra histórico local e exporta TXT/JSON. Weapon Lab tem telas Compose para catálogo, acessórios, loadouts, comparação e recomendações.

`ArsenalRepository` separa snapshots versionados, loadouts locais e fontes remotas. `SharedPreferencesArsenalStore` mantém o último catálogo, configurações e favoritos; o codec detecta dados inválidos em vez de descartá-los silenciosamente. A fonte remota e o agendador são interfaces (`RemoteArsenalDataSource` e `ArsenalSyncScheduler`), sem endpoint ou implementação WorkManager habilitados. Cada arma/acessório/recomendação guarda fonte, URL, data e status. Nenhuma estatística ou recomendação é incluída sem fonte; valores ausentes são nulos e exibidos como indisponíveis.

## Fluxo de navegação

Splash → Dashboard → módulo; a barra inferior mantém atalhos para dashboard, pesquisa, configurações e sobre. APK Analyzer opera apenas sobre arquivos locais escolhidos pelo usuário. Arsenal mantém pesquisa, filtros e edição no dispositivo; registros manuais começam não confirmados. Os demais laboratórios e Research Center identificam claramente os recursos não implementados.

## Escopo

O aplicativo é uma fundação para uso em projetos próprios ou autorizados. Não inclui integrações de análise, instrumentação de jogos, alteração de memória, ESP, automação de mira ou sistemas 3D.
