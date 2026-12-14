package com.deltalab.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.deltalab.core.designsystem.DeltaLime
import com.deltalab.core.designsystem.HudCard
import com.deltalab.core.designsystem.HudCardContent
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText
import com.deltalab.core.designsystem.ScreenHeading
import com.deltalab.core.designsystem.StatusBadge
import com.deltalab.modules.features.FeatureCatalog
import com.deltalab.modules.features.FeatureDefinition
import com.deltalab.modules.features.ModuleStatus

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onFeatureClick: (FeatureDefinition) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.testTag("dashboard_feature_grid"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                ScreenHeading("Painel de operações", "Ferramentas e laboratórios DELTA LAB")
                Text(
                    text = "MÓDULOS",
                    modifier = Modifier.padding(top = 24.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeltaLime,
                )
            }
        }
        items(FeatureCatalog.modules, key = { it.id }) { feature ->
            FeatureCard(feature, onClick = { onFeatureClick(feature) })
        }
    }
}

@Composable
private fun FeatureCard(feature: FeatureDefinition, onClick: () -> Unit) {
    HudCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        HudCardContent {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = DeltaLime,
            )
            Text(
                text = feature.title,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryText,
            )
            Text(
                text = feature.summary,
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
                maxLines = 3,
            )
            StatusBadge(
                when (feature.status) {
                    ModuleStatus.AVAILABLE -> "Disponível"
                    ModuleStatus.PARTIAL -> "Parcial · dados pendentes"
                    ModuleStatus.IN_DEVELOPMENT -> "Em desenvolvimento"
                },
            )
            Icon(
                imageVector = Icons.Outlined.ArrowForward,
                contentDescription = "Abrir ${feature.title}",
                tint = DeltaLime,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
