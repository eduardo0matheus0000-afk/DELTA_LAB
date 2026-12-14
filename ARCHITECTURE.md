# Arquitetura

O projeto é separado em módulos Gradle para manter UI, contratos de módulos e inicialização do app desacoplados:

- `:app`: atividade, navegação Compose, splash, dashboard, pesquisa, configurações e sobre.
- `:core:designsystem`: tema DELTA LAB, paletas HUD e cartões/indicadores compartilhados.
- `:modules:features`: catálogo com IDs estáveis, metadados tipados e detalhes de módulos em desenvolvimento.

`FeatureCatalog` tem nove destinos. IDs e status formam o contrato para futuras implementações; o app encaminha os IDs para rotas de navegação estáveis. APK Analyzer e os seis laboratórios de engenharia exibem que ainda não estão implementados. Research Center e Configurações têm telas próprias; Sobre é um destino adicional.

As preferências de tema são salvas localmente com SharedPreferences. Não há histórico falso, análise simulada, permissões de rede nem dependências 3D nesta missão.

As versões dos plugins e bibliotecas Android são mantidas em `gradle/libs.versions.toml`.
