# Arquitetura

## Módulos Gradle

- `:app`: atividade Android, navegação Compose, dashboard e telas de pesquisa, configurações e sobre.
- `:core:designsystem`: paleta DELTA LAB, tema Material 3 e componentes HUD reutilizáveis.
- `:modules:features`: catálogo com nove contratos de destino, metadados tipados e tela compartilhada de estado de desenvolvimento.

O catálogo fornece IDs estáveis, título, resumo, ícone e estado para cada destino. O aplicativo resolve esses IDs para destinos Compose; recursos futuros podem substituir a tela compartilhada por implementações específicas sem mudar os links do dashboard. Nenhum módulo executa análise nesta missão.

## Fluxo de navegação

Splash → Dashboard → módulo; a barra inferior mantém atalhos para dashboard, pesquisa, configurações e sobre. APK Analyzer e os laboratórios exibem seu estado não implementado. Pesquisa e configurações apresentam mensagens próprias, sem dados fictícios ou controles sem efeito.

## Escopo

O aplicativo é uma fundação para uso em projetos próprios ou autorizados. Não inclui integrações de análise, instrumentação de jogos, alteração de memória, ESP, automação de mira ou sistemas 3D.
