package com.deltalab.app.modules.arsenal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.deltalab.core.designsystem.HudCard
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText

@Composable
internal fun WeaponsTab(
    snapshot: ArsenalSnapshot,
    favoriteIds: Set<String>,
    onAdd: () -> Unit,
    onEdit: (ArsenalWeapon) -> Unit,
    onToggleFavorite: (ArsenalWeapon) -> Unit,
    onShowBuilds: (ArsenalWeapon) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var copiedWeaponId by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<WeaponCategory?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var details by remember { mutableStateOf<ArsenalWeapon?>(null) }
    val weapons = ArsenalCatalog.filter(
        snapshot.weapons,
        query,
        selectedCategory,
        favoritesOnly,
        favoriteIds,
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAdd, modifier = Modifier.weight(1f)) { Text("Adicionar arma") }
            FilterChip(
                selected = favoritesOnly,
                onClick = { favoritesOnly = !favoritesOnly },
                label = { Text("Favoritos") },
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Pesquisar armas") },
            singleLine = true,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Todas") },
                )
            }
            items(WeaponCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    label = { Text(category.label) },
                )
            }
        }
        if (weapons.isEmpty()) {
            EmptyDataCard(
                title = "Nenhuma arma cadastrada",
                message = "Adicione registros com fonte e status identificados. O catálogo não inclui dados de jogo inventados.",
            )
        } else {
            weapons.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { weapon ->
                        WeaponCard(
                            weapon = weapon,
                            best = BuildCatalog.bestCode(weapon.id, snapshot),
                            buildCount = snapshot.recommendations.count { it.weaponId == weapon.id },
                            favorite = weapon.id in favoriteIds,
                            copied = copiedWeaponId == weapon.id,
                            onCopy = { code ->
                                clipboard.setText(AnnotatedString(code))
                                copiedWeaponId = weapon.id
                            },
                            onShowBuilds = { onShowBuilds(weapon) },
                            onDetails = { details = weapon },
                            onEdit = { onEdit(weapon) },
                            onToggleFavorite = { onToggleFavorite(weapon) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
    details?.let { weapon ->
        WeaponDetailsDialog(weapon = weapon, onDismiss = { details = null })
    }
}

@Composable
private fun WeaponCard(
    weapon: ArsenalWeapon,
    best: RecommendedLoadout?,
    buildCount: Int,
    favorite: Boolean,
    copied: Boolean,
    onCopy: (String) -> Unit,
    onShowBuilds: () -> Unit,
    onDetails: () -> Unit,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HudCard(modifier = modifier, onClick = onShowBuilds) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(weapon.name, style = MaterialTheme.typography.titleLarge, color = PrimaryText, maxLines = 1)
            Text(weapon.category.label, style = MaterialTheme.typography.bodySmall, color = MutedText)
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (favorite) {
                            "Remover ${weapon.name} dos favoritos"
                        } else {
                            "Adicionar ${weapon.name} aos favoritos"
                        },
                    )
                }
                IconButton(onClick = onDetails) {
                    Icon(Icons.Outlined.Info, contentDescription = "Detalhes de ${weapon.name}")
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Editar ${weapon.name}")
                }
            }
            Text(
                if (buildCount == 1) "1 build · ver" else "$buildCount builds · ver",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
            )
            Spacer(Modifier.weight(1f))
            if (best == null) {
                Text("Sem código", style = MaterialTheme.typography.bodySmall, color = MutedText)
            } else {
                Text(
                    best.edition.label + " · " +
                        if (BuildCatalog.hasConfirmedCode(best)) "confirmado" else "não confirmado",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText,
                )
                Button(onClick = { onCopy(best.buildCode) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (copied) "Copiado!" else "Copiar código", maxLines = 1)
                }
            }
        }
    }
}
