# Arquitetura

O projeto é separado em módulos Gradle para manter UI, contratos de módulos e inicialização do app desacoplados:

- `:app`: atividade, navegação Compose, splash, dashboard, APK Analyzer local, pesquisa, configurações e sobre.
- `:core:designsystem`: tema DELTA LAB, paletas HUD e cartões/indicadores compartilhados.
- `:modules:features`: catálogo com IDs estáveis, metadados tipados e estado de disponibilidade dos módulos.

`FeatureCatalog` tem nove destinos. IDs e status formam o contrato para implementações; o app encaminha os IDs para rotas Compose estáveis. APK Analyzer usa o seletor nativo, analisa manifesto e assinaturas localmente, persiste os últimos 20 registros e exporta relatórios. Os seis laboratórios de engenharia e Research Center permanecem em estruturação.

As preferências de tema e o histórico de APKs são salvos localmente com SharedPreferences. A análise não instala nem executa o APK e não faz chamadas de rede; a rede é usada apenas pelo catálogo do Arsenal. Não há dados simulados nem dependências 3D.

As versões dos plugins e bibliotecas Android são mantidas em `gradle/libs.versions.toml`.
