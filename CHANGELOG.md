# Changelog

## Próxima atualização

- Implementado APK Analyzer local: leitura de metadados e componentes, SHA-256 do APK e certificados, histórico dos últimos 20 resultados e exportação TXT/JSON.
- A inspeção usa o seletor nativo; nenhum APK é instalado, executado ou enviado.

## Missão 03 — Arsenal

- Arsenal Compose com pesquisa, filtros de categoria, detalhes, cadastro de armas/acessórios com procedência, favoritos e recomendações baseadas somente em dados recebidos.
- Criação, edição, exclusão e persistência local de loadouts; comparação de atributos mantém campos desconhecidos como indisponíveis.
- Contratos para catálogo remoto versionado e agendamento futuro; nenhuma fonte real ou dado de jogo é embutido.
- Testes unitários e instrumentados para filtros, codecs, navegação e persistência.

## Catálogo de builds (em validação)

- A aba "Recomendados" do Arsenal virou "Builds": cadastro e edição, filtros por arma, modo, edição e favoritas, acessórios por categoria e indicação de compatibilidade.
- Código só é apresentado como confirmado com edição, versão do jogo e link da fonte.
- Seis builds Garena de Guerra incluídas automaticamente, com fonte, marcadas como não confirmadas e copiáveis para teste.
- Sete listas de acessórios de referência (edição não informada, não confirmadas), separadas dos códigos.
- Catálogo atualizável pela internet (permissão INTERNET, somente download) e ampliado com códigos e acessórios da S12 de edição não informada.
- A aba Armas virou uma grade de cards com o código em destaque e botão de copiar; tocar no card abre as builds da arma.
- Cards de armas com ícone genérico por categoria e foto opcional escolhida pelo usuário (fica só no aparelho, não vai ao catálogo).
- Registros salvos no formato anterior continuam legíveis. Armas e acessórios ainda não têm marcação de edição.

## 1.0.0 — Missão 01

- Fundação Android em Kotlin com Jetpack Compose e Material 3.
- Identidade visual original DELTA LAB, tema HUD escuro/claro e navegação celular.
- Splash, dashboard, nove destinos de módulo, Research Center, Configurações e Sobre.
- Módulos ainda não implementados aparecem explicitamente como tal; nenhum resultado é simulado.
- Preferência visual persistida localmente.
- Testes unitários e instrumentados; workflow Android CI com verificação e publicação do APK debug.
