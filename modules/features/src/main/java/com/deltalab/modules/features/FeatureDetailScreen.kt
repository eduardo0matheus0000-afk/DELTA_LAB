package com.deltalab.modules.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deltalab.core.designsystem.DeltaLime
import com.deltalab.core.designsystem.HudCard
import com.deltalab.core.designsystem.HudCardContent
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText
import com.deltalab.core.designsystem.ScreenHeading
import com.deltalab.core.designsystem.StatusBadge

@Composable
fun FeatureDetailScreen(feature: FeatureDefinition, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ScreenHeading(feature.title, feature.summary)
        HudCard {
            HudCardContent {
                Icon(
                    imageVector = Icons.Outlined.Construction,
                    contentDescription = null,
                    tint = DeltaLime,
                )
                StatusBadge("Em desenvolvimento")
                Text(
                    text = "Este módulo ainda não está implementado.",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Nenhuma análise ou resultado é produzido nesta versão. " +
                        "A integração será adicionada quando os recursos do módulo estiverem prontos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                )
            }
        }
        Text(
            text = "ESCOPO: projetos próprios ou ambientes com autorização.",
            style = MaterialTheme.typography.labelSmall,
            color = MutedText,
            modifier = Modifier.align(Alignment.Start),
        )
    }
}
