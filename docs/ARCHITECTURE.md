# Arquitetura

## Módulos Gradle

- `:app`: atividade Android, navegação Compose, dashboard, APK Analyzer, pesquisa, configurações e sobre.
- `:core:designsystem`: paleta DELTA LAB, tema Material 3 e componentes HUD reutilizáveis.
- `:modules:features`: catálogo com nove contratos de destino, metadados tipados e estados de disponibilidade.

O catálogo fornece IDs estáveis, título, resumo, ícone e estado para cada destino. O APK Analyzer é uma tela específica: usa o seletor Android, lê metadados de APK sem executar ou instalar o arquivo, calcula hashes, registra histórico local e exporta TXT/JSON. Os demais módulos ainda usam a tela compartilhada de desenvolvimento.

## Fluxo de navegação

Splash → Dashboard → módulo; a barra inferior mantém atalhos para dashboard, pesquisa, configurações e sobre. APK Analyzer opera apenas sobre arquivos locais escolhidos pelo usuário. Os laboratórios e Research Center identificam claramente os recursos não implementados.

## Escopo

O aplicativo é uma fundação para uso em projetos próprios ou autorizados. Não inclui integrações de análise, instrumentação de jogos, alteração de memória, ESP, automação de mira ou sistemas 3D.
