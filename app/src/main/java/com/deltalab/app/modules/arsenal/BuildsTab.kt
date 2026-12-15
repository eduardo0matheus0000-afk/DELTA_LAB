package com.deltalab.app.modules.arsenal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.deltalab.core.designsystem.HudCardContent
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText
import com.deltalab.core.designsystem.StatusBadge

@Composable
internal fun BuildsTab(
    snapshot: ArsenalSnapshot,
    favoriteIds: Set<String>,
    initialWeaponId: String?,
    onAdd: () -> Unit,
    onEdit: (RecommendedLoadout) -> Unit,
    onToggleFavorite: (RecommendedLoadout) -> Unit,
    onSaveAsLoadout: (RecommendedLoadout) -> Unit,
) {
    var filter by remember(initialWeaponId) { mutableStateOf(BuildFilter(weaponId = initialWeaponId)) }
    val clipboard = LocalClipboardManager.current
    val builds = BuildCatalog.filter(snapshot, filter, favoriteIds)
        .sortedByDescending { it.provenance.updatedAtEpochMillis }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(), enabled = snapshot.weapons.isNotEmpty()) {
            Text("Adicionar build")
        }
        if (snapshot.weapons.isEmpty()) {
            Text("Cadastre uma arma antes de adicionar uma build.", color = MutedText)
        }
        OutlinedTextField(
            value = filter.query,
            onValueChange = { filter = filter.copy(query = it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Pesquisar build, arma ou código") },
            singleLine = true,
        )
        EnumPicker(
            "Arma",
            listOf<ArsenalWeapon?>(null) + snapshot.weapons,
            snapshot.weapons.firstOrNull { it.id == filter.weaponId },
            { it?.name ?: "Todas" },
            "Todas",
        ) { filter = filter.copy(weaponId = it?.id) }
        EnumPicker(
            "Modo",
            listOf<GameMode?>(null) + GameMode.entries,
            filter.mode,
            { it?.label ?: "Todos" },
            "Todos",
        ) { filter = filter.copy(mode = it) }
        EnumPicker(
            "Edição",
            listOf<GameEdition?>(null) + GameEdition.entries,
            filter.edition,
            { it?.label ?: "Todas" },
            "Todas",
        ) { filter = filter.copy(edition = it) }
        FilterChip(
            selected = filter.favoritesOnly,
            onClick = { filter = filter.copy(favoritesOnly = !filter.favoritesOnly) },
            label = { Text("Somente favoritas") },
        )

        if (builds.isEmpty()) {
            EmptyDataCard(
                "Nenhuma build encontrada",
                "Ajuste os filtros. Builds e códigos só entram com fonte identificada.",
            )
        }
        builds.forEach { build ->
            val favorite = build.id in favoriteIds
            val weapon = snapshot.weapons.firstOrNull { it.id == build.weaponId }
            HudCard {
                HudCardContent {
                    Row {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(build.name, style = MaterialTheme.typography.titleMedium, color = PrimaryText)
                            Text(weapon?.name ?: "Arma não encontrada", color = MutedText)
                        }
                        IconButton(onClick = { onToggleFavorite(build) }) {
                            Icon(
                                imageVector = if (favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (favorite) {
                                    "Remover ${build.name} dos favoritos"
                                } else {
                                    "Adicionar ${build.name} aos favoritos"
                                },
                            )
                        }
                    }
                    Text(
                        build.edition.label +
                            build.gameVersion.takeIf(String::isNotBlank)?.let { " · versão $it" }.orEmpty(),
                        color = MutedText,
                    )
                    Text(
                        build.modes.sorted().joinToString { it.label }.ifBlank { "Modo não informado" },
                        color = MutedText,
                    )
                    val byId = snapshot.attachments.associateBy { it.id }
                    if (build.attachmentIds.isEmpty()) {
                        Text("Acessórios não informados", color = MutedText)
                    } else {
                        build.attachmentIds
                            .map { byId[it] }
                            .sortedBy { it?.category?.ordinal ?: Int.MAX_VALUE }
                            .forEach { attachment ->
                                Text(
                                    attachment?.let { "${it.category.label}: ${it.name}" }
                                        ?: "Acessório não encontrado",
                                    color = PrimaryText,
                                )
                            }
                    }
                    Text(BuildCatalog.compatibility(build, snapshot).label, color = MutedText)
                    StatusBadge(build.provenance.status.label)
                    Text(
                        "Fonte: ${build.provenance.sourceName} · ${updatedDate(build.provenance.updatedAtEpochMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                    )
                    if (build.provenance.sourceUrl.isNotBlank()) {
                        Text(build.provenance.sourceUrl, style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    if (build.buildCode.isNotBlank()) {
                        if (BuildCatalog.hasConfirmedCode(build)) {
                            Text("Código: ${build.buildCode}", color = PrimaryText)
                            OutlinedButton(
                                onClick = { clipboard.setText(AnnotatedString(build.buildCode)) },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Copiar código") }
                        } else {
                            Text("Código não confirmado: ${build.buildCode}", color = MutedText)
                            OutlinedButton(
                                onClick = { clipboard.setText(AnnotatedString(build.buildCode)) },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Copiar para testar (não confirmado)") }
                        }
                    }
                    Button(
                        onClick = { onSaveAsLoadout(build) },
                        enabled = BuildCatalog.compatibility(build, snapshot) != BuildCompatibility.INCOMPATIBLE,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Salvar como loadout") }
                    TextButton(onClick = { onEdit(build) }) { Text("Editar build") }
                }
            }
        }
    }
}

@Composable
internal fun BuildEditorDialog(
    snapshot: ArsenalSnapshot,
    initial: RecommendedLoadout?,
    onDismiss: () -> Unit,
    onSave: (RecommendedLoadout) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var weaponId by remember(initial) {
        mutableStateOf(initial?.weaponId ?: snapshot.weapons.firstOrNull()?.id.orEmpty())
    }
    var attachmentIds by remember(initial) { mutableStateOf(initial?.attachmentIds.orEmpty()) }
    var modes by remember(initial) { mutableStateOf(initial?.modes.orEmpty()) }
    var edition by remember(initial) { mutableStateOf(initial?.edition ?: GameEdition.UNKNOWN) }
    var gameVersion by remember(initial) { mutableStateOf(initial?.gameVersion.orEmpty()) }
    var buildCode by remember(initial) { mutableStateOf(initial?.buildCode.orEmpty()) }
    var source by remember(initial) { mutableStateOf(initial?.provenance?.sourceName.orEmpty()) }
    var sourceUrl by remember(initial) { mutableStateOf(initial?.provenance?.sourceUrl.orEmpty()) }
    var status by remember(initial) { mutableStateOf(initial?.provenance?.status ?: DataStatus.UNCONFIRMED) }
    var validation by remember { mutableStateOf<String?>(null) }

    EditorDialog(
        title = if (initial == null) "Adicionar build" else "Editar build",
        onDismiss = onDismiss,
        onSave = {
            val build = RecommendedLoadout(
                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                name = name.trim(),
                weaponId = weaponId,
                attachmentIds = attachmentIds,
                provenance = DataProvenance(status, source.trim(), sourceUrl.trim(), System.currentTimeMillis()),
                modes = modes,
                edition = edition,
                gameVersion = gameVersion.trim(),
                buildCode = buildCode.trim(),
            )
            validation = BuildCatalog.validate(build)
            if (validation == null) onSave(build)
        },
    ) {
        validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(name, { name = it }, label = { Text("Nome da build") }, singleLine = true)
        EnumPicker(
            "Arma",
            snapshot.weapons,
            snapshot.weapons.firstOrNull { it.id == weaponId },
            { it.name },
        ) { weapon ->
            if (weapon.id != weaponId) attachmentIds = emptySet()
            weaponId = weapon.id
        }
        Text("Acessórios", style = MaterialTheme.typography.labelMedium)
        snapshot.attachments
            .filter {
                it.compatibleWeaponIds.isEmpty() || weaponId in it.compatibleWeaponIds || it.id in attachmentIds
            }
            .forEach { attachment ->
                Row {
                    Checkbox(
                        checked = attachment.id in attachmentIds,
                        onCheckedChange = { selected ->
                            attachmentIds = if (selected) attachmentIds + attachment.id
                            else attachmentIds - attachment.id
                        },
                    )
                    Text(
                        "${attachment.category.label}: ${attachment.name}",
                        modifier = Modifier.padding(top = 12.dp),
                        color = PrimaryText,
                    )
                }
            }
        Text("Modos", style = MaterialTheme.typography.labelMedium)
        GameMode.entries.forEach { mode ->
            FilterChip(
                selected = mode in modes,
                onClick = { modes = if (mode in modes) modes - mode else modes + mode },
                label = { Text(mode.label) },
            )
        }
        EnumPicker("Edição", GameEdition.entries, edition, { it.label }) { edition = it }
        OutlinedTextField(gameVersion, { gameVersion = it }, label = { Text("Versão do jogo") }, singleLine = true)
        OutlinedTextField(buildCode, { buildCode = it }, label = { Text("Código da build (opcional)") }, singleLine = true)
        OutlinedTextField(source, { source = it }, label = { Text("Fonte") }, singleLine = true)
        OutlinedTextField(sourceUrl, { sourceUrl = it }, label = { Text("URL da fonte") }, singleLine = true)
        EnumPicker("Status dos dados", DataStatus.entries, status, { it.label }) { status = it }
    }
}
