package com.deltalab.modules.features

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.ui.graphics.vector.ImageVector

enum class ModuleStatus {
    AVAILABLE,
    IN_DEVELOPMENT,
}

data class FeatureDefinition(
    val id: String,
    val title: String,
    val summary: String,
    val icon: ImageVector,
    val status: ModuleStatus,
)

object FeatureCatalog {
    val modules = listOf(
        FeatureDefinition(
            id = "apk-analyzer",
            title = "APK Analyzer",
            summary = "Inspeção de pacotes locais, com escopo e permissões explícitos.",
            icon = Icons.Outlined.Security,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "game-engineering",
            title = "Game Engineering",
            summary = "Pesquisa técnica em projetos próprios e ambientes autorizados.",
            icon = Icons.Outlined.SettingsInputComponent,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "aim-lab",
            title = "Aim Lab",
            summary = "Espaço de estudo de precisão em cenários de treino controlados.",
            icon = Icons.Outlined.MyLocation,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "esp-lab",
            title = "ESP Lab",
            summary = "Laboratório reservado para visualização em projetos autorizados.",
            icon = Icons.Outlined.Visibility,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "memory-lab",
            title = "Memory Lab",
            summary = "Fundamentos de memória para aplicativos e projetos próprios.",
            icon = Icons.Outlined.Memory,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "combat-lab",
            title = "Combat Lab",
            summary = "Pesquisa de mecânicas em protótipos de combate locais.",
            icon = Icons.Outlined.Bolt,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "weapon-lab",
            title = "Weapon Lab",
            summary = "Laboratório de parâmetros de armamento em protótipos próprios.",
            icon = Icons.Outlined.SportsEsports,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "research-center",
            title = "Research Center",
            summary = "Documentação, referências e protocolos de pesquisa autorizada.",
            icon = Icons.Outlined.Science,
            status = ModuleStatus.IN_DEVELOPMENT,
        ),
        FeatureDefinition(
            id = "settings",
            title = "Configurações",
            summary = "Preferências e informações sobre a versão instalada.",
            icon = Icons.Outlined.Explore,
            status = ModuleStatus.AVAILABLE,
        ),
    )

    fun find(id: String): FeatureDefinition? = modules.firstOrNull { it.id == id }

    val gameModules: List<FeatureDefinition>
        get() = modules.filterNot { it.id == "research-center" || it.id == "settings" }
}
