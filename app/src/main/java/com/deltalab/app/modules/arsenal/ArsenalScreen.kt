package com.deltalab.app.modules.arsenal

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.deltalab.core.designsystem.HudCard
import com.deltalab.core.designsystem.HudCardContent
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText
import com.deltalab.core.designsystem.ScreenHeading
import com.deltalab.core.designsystem.StatusBadge
import java.io.IOException
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

private val arsenalTabs = listOf("Armas", "Acessórios", "Loadouts", "Comparar", "Builds")

@Composable
fun ArsenalScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val store = remember(context) {
        SharedPreferencesArsenalStore(
            context.getSharedPreferences("delta_lab_arsenal", Context.MODE_PRIVATE),
        )
    }
    val repository = remember(store) { ArsenalRepository(store, store, GitHubCatalogSource()) }
    val scope = rememberCoroutineScope()
    var syncStatus by remember { mutableStateOf("atualização ainda não verificada") }
    var syncing by remember { mutableStateOf(false) }
    var snapshot by remember { mutableStateOf(ArsenalSnapshot()) }
    var loadouts by remember { mutableStateOf(emptyList<ArsenalLoadout>()) }
    var favoriteWeaponIds by remember { mutableStateOf(emptySet<String>()) }
    var selectedTab by remember { mutableStateOf(0) }
    var favoriteBuildIds by remember { mutableStateOf(emptySet<String>()) }
    var editingBuild by remember { mutableStateOf<RecommendedLoadout?>(null) }
    var addingBuild by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var editingWeapon by remember { mutableStateOf<ArsenalWeapon?>(null) }
    var editingAttachment by remember { mutableStateOf<ArsenalAttachment?>(null) }
    var editingLoadout by remember { mutableStateOf<ArsenalLoadout?>(null) }
    var addingWeapon by remember { mutableStateOf(false) }
    var addingAttachment by remember { mutableStateOf(false) }
    var addingLoadout by remember { mutableStateOf(false) }

    suspend fun syncCatalog() {
        if (syncing) return
        syncing = true
        syncStatus = "verificando atualizações…"
        syncStatus = try {
            snapshot = repository.refreshFromRemote()
            "atualizado pela internet"
        } catch (exception: IOException) {
            "sem atualização: ${exception.message ?: "falha de conexão"}"
        } finally {
            syncing = false
        }
    }

    LaunchedEffect(repository) {
        try {
            val bundled = context.assets.open("catalog.tsv").bufferedReader().use { it.readText() }
            snapshot = repository.applyBundled(CatalogFile.parse(bundled))
            loadouts = repository.loadouts()
            favoriteWeaponIds = repository.favoriteWeaponIds()
            favoriteBuildIds = repository.favoriteBuildIds()
        } catch (exception: IOException) {
            errorMessage = exception.message ?: "Não foi possível ler os dados locais."
            return@LaunchedEffect
        }
        syncCatalog()
    }

    fun storeAction(action: () -> Unit): Boolean {
        try {
            action()
            errorMessage = null
            notice = "Alterações salvas neste dispositivo."
            return true
        } catch (exception: IOException) {
            errorMessage = exception.message ?: "Não foi possível salvar os dados locais."
            notice = null
            return false
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeading("Arsenal", "Catálogo, modificações e configurações salvas")
            Text(
                text = "Dados por fonte e atualização; atributos ausentes permanecem sem valor.",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
            )
        }
        item {
            Text(
                "Catálogo v${snapshot.version} · ${snapshot.sourceName}" +
                    (snapshot.updatedAtEpochMillis?.let { " · ${updatedDate(it)}" } ?: "") +
                    " · $syncStatus",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
            )
            TextButton(onClick = { scope.launch { syncCatalog() } }, enabled = !syncing) {
                Text("Atualizar catálogo")
            }
        }
        item {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp) {
                arsenalTabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label, maxLines = 1) },
                    )
                }
            }
        }
        errorMessage?.let { message ->
            item { Text(message, color = MaterialTheme.colorScheme.error) }
        }
        notice?.let { message ->
            item { Text(message, style = MaterialTheme.typography.bodySmall, color = MutedText) }
        }

        when (selectedTab) {
            0 -> item {
                WeaponsTab(
                    snapshot = snapshot,
                    favoriteIds = favoriteWeaponIds,
                    onAdd = { addingWeapon = true },
                    onEdit = { editingWeapon = it },
                    onToggleFavorite = { weapon ->
                        storeAction {
                            repository.setWeaponFavorite(weapon.id, weapon.id !in favoriteWeaponIds)
                            favoriteWeaponIds = repository.favoriteWeaponIds()
                        }
                    },
                )
            }
            1 -> item {
                AttachmentsTab(
                    snapshot = snapshot,
                    onAdd = { addingAttachment = true },
                    onEdit = { editingAttachment = it },
                )
            }
            2 -> item {
                LoadoutsTab(
                    snapshot = snapshot,
                    loadouts = loadouts,
                    onAdd = { addingLoadout = true },
                    onEdit = { editingLoadout = it },
                    onDelete = { loadout ->
                        storeAction {
                            repository.deleteLoadout(loadout.id)
                            loadouts = repository.loadouts()
                        }
                    },
                    onToggleFavorite = { loadout ->
                        storeAction {
                            repository.saveLoadout(loadout.copy(isFavorite = !loadout.isFavorite))
                            loadouts = repository.loadouts()
                        }
                    },
                )
            }
            3 -> item { ComparisonTab(snapshot, loadouts) }
            else -> item {
                BuildsTab(
                    snapshot = snapshot,
                    favoriteIds = favoriteBuildIds,
                    onAdd = { addingBuild = true },
                    onEdit = { editingBuild = it },
                    onToggleFavorite = { build ->
                        storeAction {
                            repository.setBuildFavorite(build.id, build.id !in favoriteBuildIds)
                            favoriteBuildIds = repository.favoriteBuildIds()
                        }
                    },
                    onSaveAsLoadout = { build ->
                        storeAction {
                            repository.saveLoadout(
                                ArsenalLoadout(
                                    name = build.name,
                                    weaponId = build.weaponId,
                                    attachmentIds = build.attachmentIds,
                                ),
                            )
                            loadouts = repository.loadouts()
                        }
                    },
                )
            }
        }
    }

    if (addingBuild || editingBuild != null) {
        BuildEditorDialog(
            snapshot = snapshot,
            initial = editingBuild,
            onDismiss = {
                addingBuild = false
                editingBuild = null
            },
            onSave = { updated ->
                storeAction {
                    val next = snapshot.copy(
                        updatedAtEpochMillis = System.currentTimeMillis(),
                        recommendations = snapshot.recommendations.filterNot { it.id == updated.id } + updated,
                    )
                    repository.saveSnapshot(next)
                    snapshot = next
                }.also {
                    if (it) {
                        addingBuild = false
                        editingBuild = null
                    }
                }
            },
        )
    }

    editingWeapon?.let { weapon ->
        WeaponEditorDialog(
            initial = weapon,
            onDismiss = { editingWeapon = null },
            onSave = { updated ->
                storeAction {
                    val next = snapshot.copy(
                        updatedAtEpochMillis = System.currentTimeMillis(),
                        weapons = snapshot.weapons.filterNot { it.id == updated.id } + updated,
                    )
                    repository.saveSnapshot(next)
                    snapshot = next
                }.also { if (it) editingWeapon = null }
            },
        )
    }
    if (addingWeapon) {
        WeaponEditorDialog(
            initial = null,
            onDismiss = { addingWeapon = false },
            onSave = { updated ->
                storeAction {
                    val next = snapshot.copy(
                        updatedAtEpochMillis = System.currentTimeMillis(),
                        weapons = snapshot.weapons + updated,
                    )
                    repository.saveSnapshot(next)
                    snapshot = next
                }.also { if (it) addingWeapon = false }
            },
        )
    }
    if (addingAttachment) {
        AttachmentEditorDialog(
            initial = null,
            weapons = snapshot.weapons,
            onDismiss = { addingAttachment = false },
            onSave = { updated ->
                storeAction {
                    val next = snapshot.copy(
                        updatedAtEpochMillis = System.currentTimeMillis(),
                        attachments = snapshot.attachments + updated,
                    )
                    repository.saveSnapshot(next)
                    snapshot = next
                }.also { if (it) addingAttachment = false }
            },
        )
    }
    editingAttachment?.let { attachment ->
        AttachmentEditorDialog(
            initial = attachment,
            weapons = snapshot.weapons,
            onDismiss = { editingAttachment = null },
            onSave = { updated ->
                storeAction {
                    val next = snapshot.copy(
                        updatedAtEpochMillis = System.currentTimeMillis(),
                        attachments = snapshot.attachments.filterNot { it.id == updated.id } + updated,
                    )
                    repository.saveSnapshot(next)
                    snapshot = next
                }.also { if (it) editingAttachment = null }
            },
        )
    }
    if (addingLoadout) {
        LoadoutEditorDialog(
            snapshot = snapshot,
            initial = null,
            onDismiss = { addingLoadout = false },
            onSave = { updated ->
                storeAction {
                    repository.saveLoadout(updated)
                    loadouts = repository.loadouts()
                }.also { if (it) addingLoadout = false }
            },
        )
    }
    editingLoadout?.let { loadout ->
        LoadoutEditorDialog(
            snapshot = snapshot,
            initial = loadout,
            onDismiss = { editingLoadout = null },
            onSave = { updated ->
                storeAction {
                    repository.saveLoadout(updated)
                    loadouts = repository.loadouts()
                }.also { if (it) editingLoadout = null }
            },
        )
    }
}

@Composable
private fun WeaponsTab(
    snapshot: ArsenalSnapshot,
    favoriteIds: Set<String>,
    onAdd: () -> Unit,
    onEdit: (ArsenalWeapon) -> Unit,
    onToggleFavorite: (ArsenalWeapon) -> Unit,
) {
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
            weapons.forEach { weapon ->
                HudCard(onClick = { details = weapon }) {
                    HudCardContent {
                        Row {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(weapon.name, style = MaterialTheme.typography.titleMedium, color = PrimaryText)
                                Text(weapon.category.label, color = MutedText)
                                StatusBadge(weapon.provenance.status.label)
                            }
                            IconButton(
                                onClick = { onToggleFavorite(weapon) },
                                modifier = Modifier.semantics {
                                    contentDescription = if (weapon.id in favoriteIds) {
                                        "Remover ${weapon.name} dos favoritos"
                                    } else {
                                        "Adicionar ${weapon.name} aos favoritos"
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (weapon.id in favoriteIds) {
                                        Icons.Outlined.Favorite
                                    } else {
                                        Icons.Outlined.FavoriteBorder
                                    },
                                    contentDescription = null,
                                )
                            }
                            IconButton(
                                onClick = { onEdit(weapon) },
                                modifier = Modifier.semantics {
                                    contentDescription = "Editar ${weapon.name}"
                                },
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
    details?.let { weapon ->
        WeaponDetailsDialog(weapon = weapon, onDismiss = { details = null })
    }
}

@Composable
private fun AttachmentsTab(
    snapshot: ArsenalSnapshot,
    onAdd: () -> Unit,
    onEdit: (ArsenalAttachment) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Adicionar acessório") }
        if (snapshot.attachments.isEmpty()) {
            EmptyDataCard(
                title = "Nenhum acessório cadastrado",
                message = "Cadastre modificações com fonte e status. Compatibilidade desconhecida não será presumida.",
            )
        } else {
            snapshot.attachments.forEach { attachment ->
                HudCard {
                    HudCardContent {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(attachment.name, style = MaterialTheme.typography.titleMedium, color = PrimaryText)
                                Text(attachment.category.label, color = MutedText)
                                StatusBadge(attachment.provenance.status.label)
                            }
                            IconButton(
                                onClick = { onEdit(attachment) },
                                modifier = Modifier.semantics {
                                    contentDescription = "Editar ${attachment.name}"
                                },
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadoutsTab(
    snapshot: ArsenalSnapshot,
    loadouts: List<ArsenalLoadout>,
    onAdd: () -> Unit,
    onEdit: (ArsenalLoadout) -> Unit,
    onDelete: (ArsenalLoadout) -> Unit,
    onToggleFavorite: (ArsenalLoadout) -> Unit,
) {
    var deleting by remember { mutableStateOf<ArsenalLoadout?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            enabled = snapshot.weapons.isNotEmpty(),
        ) { Text("Criar loadout") }
        if (snapshot.weapons.isEmpty()) {
            Text(
                "Cadastre uma arma antes de montar um loadout.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
            )
        } else if (loadouts.isEmpty()) {
            EmptyDataCard("Nenhum loadout salvo", "Monte uma configuração para guardá-la neste dispositivo.")
        } else {
            loadouts.forEach { loadout ->
                val weapon = snapshot.weapons.firstOrNull { it.id == loadout.weaponId }
                val attachmentNames = snapshot.attachments
                    .filter { it.id in loadout.attachmentIds }
                    .joinToString { it.name }
                HudCard {
                    HudCardContent {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(loadout.name, style = MaterialTheme.typography.titleMedium, color = PrimaryText)
                                Text(weapon?.name ?: "Arma não encontrada", color = MutedText)
                                Text(
                                    if (attachmentNames.isBlank()) "Sem acessórios selecionados" else attachmentNames,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText,
                                )
                            }
                            IconButton(
                                onClick = { onToggleFavorite(loadout) },
                                modifier = Modifier.semantics {
                                    contentDescription = if (loadout.isFavorite) {
                                        "Remover ${loadout.name} dos favoritos"
                                    } else {
                                        "Adicionar ${loadout.name} aos favoritos"
                                    }
                                },
                            ) {
                                Icon(
                                    if (loadout.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = null,
                                )
                            }
                            IconButton(
                                onClick = { onEdit(loadout) },
                                modifier = Modifier.semantics {
                                    contentDescription = "Editar ${loadout.name}"
                                },
                            ) { Icon(Icons.Outlined.Edit, contentDescription = null) }
                            IconButton(
                                onClick = { deleting = loadout },
                                modifier = Modifier.semantics {
                                    contentDescription = "Excluir ${loadout.name}"
                                },
                            ) { Icon(Icons.Outlined.Delete, contentDescription = null) }
                        }
                    }
                }
            }
        }
    }
    deleting?.let { loadout ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Excluir loadout?") },
            text = { Text(loadout.name) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(loadout)
                    deleting = null
                }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun ComparisonTab(snapshot: ArsenalSnapshot, loadouts: List<ArsenalLoadout>) {
    var firstId by remember(loadouts) { mutableStateOf(loadouts.firstOrNull()?.id.orEmpty()) }
    var secondId by remember(loadouts) { mutableStateOf(loadouts.getOrNull(1)?.id.orEmpty()) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (loadouts.isEmpty()) {
            EmptyDataCard("Nada para comparar", "Salve ao menos um loadout para comparar atributos disponíveis.")
            return@Column
        }
        LoadoutPicker("Configuração A", loadouts, firstId) { firstId = it }
        LoadoutPicker("Configuração B", loadouts, secondId) { secondId = it }
        val first = loadouts.firstOrNull { it.id == firstId }
        val second = loadouts.firstOrNull { it.id == secondId }
        val firstStats = snapshot.weapons.firstOrNull { it.id == first?.weaponId }?.stats
        val secondStats = snapshot.weapons.firstOrNull { it.id == second?.weaponId }?.stats
        HudCard {
            HudCardContent {
                Text("Atributo", style = MaterialTheme.typography.titleSmall, color = PrimaryText)
                ComparisonRow("Recuo", firstStats?.recoil, secondStats?.recoil)
                ComparisonRow("Precisão", firstStats?.accuracy, secondStats?.accuracy)
                ComparisonRow("Estabilidade", firstStats?.stability, secondStats?.stability)
                ComparisonRow("Mobilidade", firstStats?.mobility, secondStats?.mobility)
                Text(
                    "Valores exibidos conforme cadastrados na fonte; “—” significa dado indisponível.",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                )
            }
        }
    }
}

@Composable
private fun WeaponEditorDialog(
    initial: ArsenalWeapon?,
    onDismiss: () -> Unit,
    onSave: (ArsenalWeapon) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var category by remember(initial) { mutableStateOf(initial?.category ?: WeaponCategory.OTHER) }
    var source by remember(initial) { mutableStateOf(initial?.provenance?.sourceName.orEmpty()) }
    var sourceUrl by remember(initial) { mutableStateOf(initial?.provenance?.sourceUrl.orEmpty()) }
    var status by remember(initial) { mutableStateOf(initial?.provenance?.status ?: DataStatus.UNCONFIRMED) }
    var recoil by remember(initial) { mutableStateOf(initial?.stats?.recoil?.toString().orEmpty()) }
    var accuracy by remember(initial) { mutableStateOf(initial?.stats?.accuracy?.toString().orEmpty()) }
    var stability by remember(initial) { mutableStateOf(initial?.stats?.stability?.toString().orEmpty()) }
    var mobility by remember(initial) { mutableStateOf(initial?.stats?.mobility?.toString().orEmpty()) }
    var validation by remember { mutableStateOf<String?>(null) }
    EditorDialog(
        title = if (initial == null) "Adicionar arma" else "Editar arma",
        onDismiss = onDismiss,
        onSave = {
            val parsedStats = listOf(recoil, accuracy, stability, mobility).map { value ->
                value.takeIf(String::isNotBlank)?.replace(',', '.')?.toDoubleOrNull()
            }
            if (name.isBlank() || source.isBlank()) {
                validation = "Informe o nome da arma e a fonte dos dados."
            } else if (listOf(recoil, accuracy, stability, mobility).zip(parsedStats).any { (input, value) ->
                    input.isNotBlank() && (value == null || !value.isFinite())
                }) {
                validation = "Os atributos devem ser números finitos ou ficar vazios."
            } else {
                onSave(
                    ArsenalWeapon(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        name = name.trim(),
                        category = category,
                        stats = WeaponStats(parsedStats[0], parsedStats[1], parsedStats[2], parsedStats[3]),
                        provenance = DataProvenance(
                            status,
                            source.trim(),
                            sourceUrl.trim(),
                            System.currentTimeMillis(),
                        ),
                    ),
                )
            }
        },
    ) {
        OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true)
        EnumPicker("Categoria", WeaponCategory.entries, category, { it.label }) { category = it }
        OutlinedTextField(source, { source = it }, label = { Text("Fonte") }, singleLine = true)
        OutlinedTextField(sourceUrl, { sourceUrl = it }, label = { Text("URL da fonte (opcional)") }, singleLine = true)
        EnumPicker("Status dos dados", DataStatus.entries, status, { it.label }) { status = it }
        Text("Atributos fornecidos pela fonte (opcionais)", style = MaterialTheme.typography.labelMedium)
        OutlinedTextField(recoil, { recoil = it }, label = { Text("Recuo") }, singleLine = true)
        OutlinedTextField(accuracy, { accuracy = it }, label = { Text("Precisão") }, singleLine = true)
        OutlinedTextField(stability, { stability = it }, label = { Text("Estabilidade") }, singleLine = true)
        OutlinedTextField(mobility, { mobility = it }, label = { Text("Mobilidade") }, singleLine = true)
        validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun AttachmentEditorDialog(
    initial: ArsenalAttachment?,
    weapons: List<ArsenalWeapon>,
    onDismiss: () -> Unit,
    onSave: (ArsenalAttachment) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var category by remember(initial) { mutableStateOf(initial?.category ?: AttachmentCategory.OTHER) }
    var source by remember(initial) { mutableStateOf(initial?.provenance?.sourceName.orEmpty()) }
    var sourceUrl by remember(initial) { mutableStateOf(initial?.provenance?.sourceUrl.orEmpty()) }
    var status by remember(initial) { mutableStateOf(initial?.provenance?.status ?: DataStatus.UNCONFIRMED) }
    var compatibleWeaponIds by remember(initial) { mutableStateOf(initial?.compatibleWeaponIds.orEmpty()) }
    var validation by remember { mutableStateOf<String?>(null) }
    EditorDialog(
        title = if (initial == null) "Adicionar acessório" else "Editar acessório",
        onDismiss = onDismiss,
        onSave = {
            if (name.isBlank() || source.isBlank()) {
                validation = "Informe o nome e a fonte dos dados."
            } else {
                onSave(
                    ArsenalAttachment(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        name = name.trim(),
                        category = category,
                        compatibleWeaponIds = compatibleWeaponIds,
                        provenance = DataProvenance(
                            status,
                            source.trim(),
                            sourceUrl.trim(),
                            System.currentTimeMillis(),
                        ),
                    ),
                )
            }
        },
    ) {
        OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true)
        EnumPicker("Categoria", AttachmentCategory.entries, category, { it.label }) { category = it }
        OutlinedTextField(source, { source = it }, label = { Text("Fonte") }, singleLine = true)
        OutlinedTextField(sourceUrl, { sourceUrl = it }, label = { Text("URL da fonte (opcional)") }, singleLine = true)
        EnumPicker("Status dos dados", DataStatus.entries, status, { it.label }) { status = it }
        Text("Compatibilidade cadastrada", style = MaterialTheme.typography.labelMedium)
        if (weapons.isEmpty()) {
            Text("Cadastre armas antes de declarar compatibilidade.", color = MutedText)
        } else {
            weapons.forEach { weapon ->
                Row {
                    Checkbox(
                        checked = weapon.id in compatibleWeaponIds,
                        onCheckedChange = { selected ->
                            compatibleWeaponIds = if (selected) compatibleWeaponIds + weapon.id
                            else compatibleWeaponIds - weapon.id
                        },
                    )
                    Text(weapon.name, modifier = Modifier.padding(top = 12.dp), color = PrimaryText)
                }
            }
        }
        Text(
            "Sem armas selecionadas, a compatibilidade fica não informada.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedText,
        )
        validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun LoadoutEditorDialog(
    snapshot: ArsenalSnapshot,
    initial: ArsenalLoadout?,
    onDismiss: () -> Unit,
    onSave: (ArsenalLoadout) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var weaponId by remember(initial) {
        mutableStateOf(initial?.weaponId ?: snapshot.weapons.firstOrNull()?.id.orEmpty())
    }
    var attachmentIds by remember(initial) { mutableStateOf(initial?.attachmentIds.orEmpty()) }
    var validation by remember { mutableStateOf<String?>(null) }
    EditorDialog(
        title = if (initial == null) "Criar loadout" else "Editar loadout",
        onDismiss = onDismiss,
        onSave = {
            if (name.isBlank() || snapshot.weapons.none { it.id == weaponId }) {
                validation = "Informe um nome e selecione uma arma cadastrada."
            } else {
                onSave(
                    ArsenalLoadout(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        name = name.trim(),
                        weaponId = weaponId,
                        attachmentIds = attachmentIds,
                        isFavorite = initial?.isFavorite ?: false,
                        updatedAtEpochMillis = System.currentTimeMillis(),
                    ),
                )
            }
        },
    ) {
        OutlinedTextField(name, { name = it }, label = { Text("Nome do loadout") }, singleLine = true)
        EnumPicker(
            "Arma",
            snapshot.weapons,
            snapshot.weapons.firstOrNull { it.id == weaponId },
            { it.name },
        ) { selectedWeapon ->
            weaponId = selectedWeapon.id
            attachmentIds = attachmentIds.filterTo(mutableSetOf()) { id ->
                val attachment = snapshot.attachments.firstOrNull { it.id == id }
                attachment == null || attachment.compatibleWeaponIds.isEmpty() ||
                    selectedWeapon.id in attachment.compatibleWeaponIds
            }
        }
        Text("Acessórios", style = MaterialTheme.typography.labelMedium)
        snapshot.attachments.forEach { attachment ->
            val incompatible = attachment.compatibleWeaponIds.isNotEmpty() &&
                weaponId !in attachment.compatibleWeaponIds
            Row {
                Checkbox(
                    checked = attachment.id in attachmentIds,
                    enabled = !incompatible,
                    onCheckedChange = { selected ->
                        attachmentIds = if (selected) attachmentIds + attachment.id
                        else attachmentIds - attachment.id
                    },
                )
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Text(attachment.name, color = PrimaryText)
                    Text(
                        when {
                            incompatible -> "Não compatível com a arma selecionada"
                            attachment.compatibleWeaponIds.isEmpty() -> "Compatibilidade não informada"
                            else -> attachment.provenance.status.label
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                    )
                }
            }
        }
        validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun WeaponDetailsDialog(weapon: ArsenalWeapon, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(weapon.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Categoria: ${weapon.category.label}")
                Text("Recuo: ${weapon.stats.recoil?.toString() ?: "—"}")
                Text("Precisão: ${weapon.stats.accuracy?.toString() ?: "—"}")
                Text("Estabilidade: ${weapon.stats.stability?.toString() ?: "—"}")
                Text("Mobilidade: ${weapon.stats.mobility?.toString() ?: "—"}")
                Text("Status: ${weapon.provenance.status.label}")
                Text("Fonte: ${weapon.provenance.sourceName}")
                Text("Atualizado: ${updatedDate(weapon.provenance.updatedAtEpochMillis)}")
                if (weapon.provenance.sourceUrl.isNotBlank()) Text(weapon.provenance.sourceUrl)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
    )
}

@Composable
private fun LoadoutPicker(
    label: String,
    loadouts: List<ArsenalLoadout>,
    selectedId: String,
    onSelected: (String) -> Unit,
) {
    EnumPicker(label, loadouts, loadouts.firstOrNull { it.id == selectedId }, { it.name }) { onSelected(it.id) }
}

@Composable
private fun ComparisonRow(label: String, first: Double?, second: Double?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = PrimaryText)
        Text(first?.toString() ?: "—", color = MutedText)
        Text(second?.toString() ?: "—", color = MutedText)
    }
}

@Composable
internal fun <T> EnumPicker(
    label: String,
    values: List<T>,
    selected: T?,
    text: (T) -> String,
    emptyText: String = "Selecione",
    onSelected: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: ${selected?.let(text) ?: emptyText}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            values.forEach { value ->
                DropdownMenuItem(
                    text = { Text(text(value)) },
                    onClick = {
                        onSelected(value)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
internal fun EditorDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = { content() }) }
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
internal fun EmptyDataCard(title: String, message: String) {
    HudCard {
        HudCardContent {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PrimaryText)
            Spacer(Modifier.height(6.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MutedText)
        }
    }
}

internal fun updatedDate(epochMillis: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(epochMillis))
