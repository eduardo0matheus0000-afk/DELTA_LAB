package com.deltalab.app.modules

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector

enum class ModuleAvailability {
    AVAILABLE,
    PARTIAL,
    IN_DEVELOPMENT
}

data class ModuleDefinition(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val availability: ModuleAvailability,
    val sections: List<String>
)

object ModuleCatalog {
    val modules = listOf(
        ModuleDefinition(
            route = "apk-analyzer",
            title = "APK Analyzer",
            subtitle = "Pacotes e metadados",
            icon = Icons.Default.Security,
            availability = ModuleAvailability.AVAILABLE,
            sections = listOf("Importar APK", "Histórico de análises", "Resultados")
        ),
        ModuleDefinition(
            route = "game-engineering",
            title = "Game Engineering",
            subtitle = "Ambiente de simulação",
            icon = Icons.Default.Build,
            availability = ModuleAvailability.IN_DEVELOPMENT,
            sections = listOf("Ambiente 3D", "Coordenadas", "Câmera", "Física", "Entidades")
        ),
        ModuleDefinition(
            route = "aim-lab",
            title = "Aim Lab",
            subtitle = "Treinamento em ambiente próprio",
            icon = Icons.Default.TrackChanges,
            availability = ModuleAvailability.IN_DEVELOPMENT,
            sections = listOf("Treinamento", "Estatísticas", "Configurações", "Simulação")
        ),
        ModuleDefinition(
            route = "esp-lab",
            title = "ESP Lab",
            subtitle = "Visualização em ambiente autorizado",
            icon = Icons.Default.Explore,
            availability = ModuleAvailability.IN_DEVELOPMENT,
            sections = listOf("Visualização de entidades", "Exibição", "Legenda", "Demonstração")
        ),
        ModuleDefinition(
            route = "memory-lab",
            title = "Memory Lab",
            subtitle = "Conceitos de memória",
            icon = Icons.Default.Memory,
            availability = ModuleAvailability.IN_DEVELOPMENT,
            sections = listOf("Visão geral", "Stack", "Heap", "Estruturas de memória")
        ),
        ModuleDefinition(
            route = "combat-lab",
            title = "Combat Lab",
            subtitle = "Parâmetros de simulação",
            icon = Icons.Default.Bolt,
            availability = ModuleAvailability.IN_DEVELOPMENT,
            sections = listOf("Balística", "Recuo", "Movimentação", "Configurações")
        ),
        ModuleDefinition(
            route = "weapon-lab",
            title = "Weapon Lab",
            subtitle = "Pesquisa e configuração",
            icon = Icons.Default.Tune,
            availability = ModuleAvailability.IN_DEVELOPMENT,
            sections = listOf(
                "Catálogo de armas",
                "Loadouts e acessórios",
                "Comparação de configurações",
                "Builds salvas",
                "Recomendações",
                "Filtros por categoria"
            )
        ),
        ModuleDefinition(
            route = "research-center",
            title = "Research Center",
            subtitle = "Biblioteca e relatórios",
            icon = Icons.Default.Science,
            availability = ModuleAvailability.IN_DEVELOPMENT,
            sections = listOf("Biblioteca técnica", "Pesquisas", "Histórico", "Relatórios", "Configurações")
        )
    )

    fun find(route: String): ModuleDefinition? = modules.firstOrNull { it.route == route }
}
