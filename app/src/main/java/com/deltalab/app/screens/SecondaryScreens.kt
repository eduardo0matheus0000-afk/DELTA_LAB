package com.deltalab.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.deltalab.core.designsystem.DeltaLime
import com.deltalab.core.designsystem.HudCard
import com.deltalab.core.designsystem.HudCardContent
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText
import com.deltalab.core.designsystem.ScreenHeading
import com.deltalab.core.designsystem.StatusBadge

@Composable
fun ResearchScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ScreenHeading("Research Center", "Referências e protocolos de pesquisa")
        HudCard {
            HudCardContent {
                Icon(Icons.Outlined.Science, contentDescription = null, tint = DeltaLime)
                StatusBadge("Em estruturação")
                Text(
                    "O centro de pesquisa ainda está sendo estruturado.",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText,
                )
                Text(
                    "Nenhuma fonte ou resultado de pesquisa é apresentado como verificado nesta versão.",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ScreenHeading("Configurações", "Preferências do aplicativo")
        HudCard {
            HudCardContent {
                Icon(Icons.Outlined.Settings, contentDescription = null, tint = DeltaLime)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tema escuro", color = PrimaryText)
                        Text(
                            "Preferência salva neste dispositivo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText,
                        )
                    }
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = onThemeChanged,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .semantics { contentDescription = "Tema escuro" },
                    )
                }
            }
        }
    }
}

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ScreenHeading("Sobre o DELTA LAB", "Fundação nativa para Android")
        HudCard {
            HudCardContent {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = DeltaLime)
                Text(
                    "DELTA LAB",
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryText,
                )
                Text(
                    "Versão 1.0.0 · Missão 01",
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                )
                Text(
                    "Aplicativo independente para estudo de engenharia em projetos próprios e ambientes autorizados.",
                    modifier = Modifier.padding(top = 14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryText,
                )
            }
        }
    }
}
