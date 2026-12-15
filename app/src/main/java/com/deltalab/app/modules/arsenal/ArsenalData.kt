package com.deltalab.app.modules.arsenal

import android.content.SharedPreferences
import java.io.IOException
import java.util.Base64
import java.util.UUID

enum class WeaponCategory(val label: String) {
    ASSAULT_RIFLE("Rifle de assalto"),
    SUBMACHINE_GUN("Submetralhadora"),
    BATTLE_RIFLE("Rifle de batalha"),
    SNIPER_RIFLE("Rifle de precisão"),
    MARKSMAN_RIFLE("Rifle de atirador"),
    SHOTGUN("Escopeta"),
    LIGHT_MACHINE_GUN("Metralhadora leve"),
    PISTOL("Pistola"),
    OTHER("Outra"),
}

enum class AttachmentCategory(val label: String) {
    SIGHT("Mira"),
    MUZZLE("Boca"),
    BARREL("Cano"),
    GRIP("Empunhadura"),
    MAGAZINE("Carregador"),
    STOCK("Coronha"),
    OTHER("Outro"),
}

enum class DataStatus(val label: String) {
    CONFIRMED("Confirmado"),
    UNCONFIRMED("Não confirmado"),
    OUTDATED("Desatualizado"),
}

data class DataProvenance(
    val status: DataStatus = DataStatus.UNCONFIRMED,
    val sourceName: String,
    val sourceUrl: String = "",
    val updatedAtEpochMillis: Long,
)

data class WeaponStats(
    val recoil: Double? = null,
    val accuracy: Double? = null,
    val stability: Double? = null,
    val mobility: Double? = null,
)

data class ArsenalWeapon(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: WeaponCategory,
    val stats: WeaponStats = WeaponStats(),
    val provenance: DataProvenance,
)

data class ArsenalAttachment(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: AttachmentCategory,
    val compatibleWeaponIds: Set<String> = emptySet(),
    val provenance: DataProvenance,
)

data class RecommendedLoadout(
    val id: String,
    val name: String,
    val weaponId: String,
    val attachmentIds: Set<String>,
    val provenance: DataProvenance,
    val modes: Set<GameMode> = emptySet(),
    val edition: GameEdition = GameEdition.UNKNOWN,
    val gameVersion: String = "",
    val buildCode: String = "",
)

data class ArsenalSnapshot(
    val version: Long = 0,
    val updatedAtEpochMillis: Long? = null,
    val sourceName: String = "Catálogo local",
    val weapons: List<ArsenalWeapon> = emptyList(),
    val attachments: List<ArsenalAttachment> = emptyList(),
    val recommendations: List<RecommendedLoadout> = emptyList(),
)

data class ArsenalLoadout(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val weaponId: String,
    val attachmentIds: Set<String>,
    val isFavorite: Boolean = false,
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
)

interface ArsenalSnapshotStore {
    fun read(): ArsenalSnapshot
    fun write(snapshot: ArsenalSnapshot)
    fun readCatalogBase(): ArsenalSnapshot
    fun writeCatalogBase(snapshot: ArsenalSnapshot)
}

interface ArsenalLoadoutStore {
    fun readLoadouts(): List<ArsenalLoadout>
    fun writeLoadouts(loadouts: List<ArsenalLoadout>)
    fun readFavoriteWeaponIds(): Set<String>
    fun writeFavoriteWeaponIds(ids: Set<String>)
    fun readFavoriteBuildIds(): Set<String>
    fun writeFavoriteBuildIds(ids: Set<String>)
}

fun interface RemoteArsenalDataSource {
    suspend fun fetchSnapshot(): ArsenalSnapshot
}

fun interface ArsenalSyncScheduler {
    fun scheduleUniqueSync()
}

class ArsenalRepository(
    private val snapshotStore: ArsenalSnapshotStore,
    private val loadoutStore: ArsenalLoadoutStore,
    private val remoteDataSource: RemoteArsenalDataSource? = null,
) {
    fun snapshot(): ArsenalSnapshot = snapshotStore.read()

    fun saveSnapshot(snapshot: ArsenalSnapshot) = snapshotStore.write(snapshot)

    /** Aplica o catálogo embutido no APK somente se ele for mais novo que o já aplicado. */
    fun applyBundled(bundled: ArsenalSnapshot): ArsenalSnapshot =
        if (bundled.version > snapshot().version) applyCatalog(bundled) else snapshot()

    private fun applyCatalog(incoming: ArsenalSnapshot): ArsenalSnapshot {
        val result = CatalogMerge.merge(snapshot(), snapshotStore.readCatalogBase(), incoming)
        snapshotStore.write(result.merged)
        snapshotStore.writeCatalogBase(result.base)
        return result.merged
    }

    fun loadouts(): List<ArsenalLoadout> = loadoutStore.readLoadouts()

    fun saveLoadout(loadout: ArsenalLoadout) {
        val current = loadouts()
        val updated = if (current.any { it.id == loadout.id }) {
            current.map { if (it.id == loadout.id) loadout else it }
        } else {
            current + loadout
        }
        loadoutStore.writeLoadouts(updated)
    }

    fun deleteLoadout(id: String) {
        loadoutStore.writeLoadouts(loadouts().filterNot { it.id == id })
    }

    fun favoriteWeaponIds(): Set<String> = loadoutStore.readFavoriteWeaponIds()

    fun setWeaponFavorite(id: String, favorite: Boolean) {
        val ids = favoriteWeaponIds().toMutableSet()
        if (favorite) ids.add(id) else ids.remove(id)
        loadoutStore.writeFavoriteWeaponIds(ids)
    }

    fun favoriteBuildIds(): Set<String> = loadoutStore.readFavoriteBuildIds()

    fun setBuildFavorite(id: String, favorite: Boolean) {
        val ids = favoriteBuildIds()
        loadoutStore.writeFavoriteBuildIds(if (favorite) ids + id else ids - id)
    }

    suspend fun refreshFromRemote(): ArsenalSnapshot {
        val source = remoteDataSource
            ?: throw IOException("Nenhuma fonte remota de catálogo foi configurada.")
        val next = source.fetchSnapshot()
        if (next.version < snapshot().version) {
            throw IOException("A versão remota é anterior à versão local.")
        }
        return applyCatalog(next)
    }
}

class SharedPreferencesArsenalStore(
    private val preferences: SharedPreferences,
) : ArsenalSnapshotStore, ArsenalLoadoutStore {
    override fun read(): ArsenalSnapshot =
        preferences.getString(KEY_SNAPSHOT, null)?.let(ArsenalDataCodec::decodeSnapshot)
            ?: ArsenalSnapshot()

    override fun write(snapshot: ArsenalSnapshot) {
        if (!preferences.edit().putString(KEY_SNAPSHOT, ArsenalDataCodec.encodeSnapshot(snapshot)).commit()) {
            throw IOException("Não foi possível salvar o catálogo local.")
        }
    }

    override fun readCatalogBase(): ArsenalSnapshot =
        preferences.getString(KEY_CATALOG_BASE, null)?.let(ArsenalDataCodec::decodeSnapshot)
            ?: ArsenalSnapshot()

    override fun writeCatalogBase(snapshot: ArsenalSnapshot) {
        val encoded = ArsenalDataCodec.encodeSnapshot(snapshot)
        if (!preferences.edit().putString(KEY_CATALOG_BASE, encoded).commit()) {
            throw IOException("Não foi possível salvar o catálogo local.")
        }
    }

    override fun readLoadouts(): List<ArsenalLoadout> =
        preferences.getString(KEY_LOADOUTS, null)?.let(ArsenalDataCodec::decodeLoadouts)
            ?: emptyList()

    override fun writeLoadouts(loadouts: List<ArsenalLoadout>) {
        if (!preferences.edit().putString(KEY_LOADOUTS, ArsenalDataCodec.encodeLoadouts(loadouts)).commit()) {
            throw IOException("Não foi possível salvar os loadouts.")
        }
    }

    override fun readFavoriteWeaponIds(): Set<String> =
        preferences.getString(KEY_FAVORITES, null)?.let(ArsenalDataCodec::decodeStringSet) ?: emptySet()

    override fun writeFavoriteWeaponIds(ids: Set<String>) {
        if (!preferences.edit().putString(KEY_FAVORITES, ArsenalDataCodec.encodeStringSet(ids)).commit()) {
            throw IOException("Não foi possível salvar os favoritos.")
        }
    }

    override fun readFavoriteBuildIds(): Set<String> =
        preferences.getString(KEY_FAVORITE_BUILDS, null)?.let(ArsenalDataCodec::decodeStringSet) ?: emptySet()

    override fun writeFavoriteBuildIds(ids: Set<String>) {
        if (!preferences.edit().putString(KEY_FAVORITE_BUILDS, ArsenalDataCodec.encodeStringSet(ids)).commit()) {
            throw IOException("Não foi possível salvar as builds favoritas.")
        }
    }

    private companion object {
        const val KEY_SNAPSHOT = "arsenal_snapshot_v1"
        const val KEY_CATALOG_BASE = "arsenal_catalog_base_v1"
        const val KEY_LOADOUTS = "arsenal_loadouts_v1"
        const val KEY_FAVORITES = "arsenal_favorites_v1"
        const val KEY_FAVORITE_BUILDS = "arsenal_favorite_builds_v1"
    }
}

object ArsenalCatalog {
    fun filter(
        weapons: List<ArsenalWeapon>,
        query: String,
        category: WeaponCategory?,
        favoritesOnly: Boolean,
        favoriteIds: Set<String>,
    ): List<ArsenalWeapon> = weapons.filter { weapon ->
        (query.isBlank() || weapon.name.contains(query.trim(), ignoreCase = true)) &&
            (category == null || weapon.category == category) &&
            (!favoritesOnly || weapon.id in favoriteIds)
    }
}

internal object ArsenalDataCodec {
    fun encodeSnapshot(snapshot: ArsenalSnapshot): String = buildList {
        add(record("S", snapshot.version.toString(), snapshot.updatedAtEpochMillis?.toString().orEmpty(), snapshot.sourceName))
        snapshot.weapons.forEach { weapon ->
            add(
                record(
                    "W",
                    weapon.id,
                    weapon.name,
                    weapon.category.name,
                    weapon.stats.recoil.wire(),
                    weapon.stats.accuracy.wire(),
                    weapon.stats.stability.wire(),
                    weapon.stats.mobility.wire(),
                    weapon.provenance.status.name,
                    weapon.provenance.sourceName,
                    weapon.provenance.sourceUrl,
                    weapon.provenance.updatedAtEpochMillis.toString(),
                ),
            )
        }
        snapshot.attachments.forEach { attachment ->
            add(
                record(
                    "A",
                    attachment.id,
                    attachment.name,
                    attachment.category.name,
                    encodeIds(attachment.compatibleWeaponIds),
                    attachment.provenance.status.name,
                    attachment.provenance.sourceName,
                    attachment.provenance.sourceUrl,
                    attachment.provenance.updatedAtEpochMillis.toString(),
                ),
            )
        }
        snapshot.recommendations.forEach { recommendation ->
            add(
                record(
                    "R",
                    recommendation.id,
                    recommendation.name,
                    recommendation.weaponId,
                    encodeIds(recommendation.attachmentIds),
                    recommendation.provenance.status.name,
                    recommendation.provenance.sourceName,
                    recommendation.provenance.sourceUrl,
                    recommendation.provenance.updatedAtEpochMillis.toString(),
                    encodeIds(recommendation.modes.mapTo(mutableSetOf()) { it.name }),
                    recommendation.edition.name,
                    recommendation.gameVersion,
                    recommendation.buildCode,
                ),
            )
        }
    }.joinToString("\n")

    fun decodeSnapshot(serialized: String): ArsenalSnapshot {
        try {
            var version = 0L
            var updatedAt: Long? = null
            var sourceName = "Catálogo local"
            var headerFound = false
            val weapons = mutableListOf<ArsenalWeapon>()
            val attachments = mutableListOf<ArsenalAttachment>()
            val recommendations = mutableListOf<RecommendedLoadout>()
            serialized.lineSequence().filter(String::isNotBlank).forEach { line ->
                val fields = parseRecord(line)
                when (fields.firstOrNull()) {
                    "S" -> {
                        require(fields.size == 4 && !headerFound)
                        headerFound = true
                        version = fields[1].toLong()
                        require(version >= 0)
                        updatedAt = fields[2].toLongOrNull()
                        sourceName = fields[3]
                    }
                    "W" -> {
                        require(fields.size == 12)
                        weapons += ArsenalWeapon(
                            id = fields[1],
                            name = fields[2],
                            category = WeaponCategory.valueOf(fields[3]),
                            stats = WeaponStats(
                                recoil = fields[4].parseOptionalDouble(),
                                accuracy = fields[5].parseOptionalDouble(),
                                stability = fields[6].parseOptionalDouble(),
                                mobility = fields[7].parseOptionalDouble(),
                            ),
                            provenance = DataProvenance(
                                status = DataStatus.valueOf(fields[8]),
                                sourceName = fields[9],
                                sourceUrl = fields[10],
                                updatedAtEpochMillis = fields[11].toLong(),
                            ),
                        )
                    }
                    "A" -> {
                        require(fields.size == 9)
                        attachments += ArsenalAttachment(
                            id = fields[1],
                            name = fields[2],
                            category = AttachmentCategory.valueOf(fields[3]),
                            compatibleWeaponIds = decodeIds(fields[4]),
                            provenance = DataProvenance(
                                status = DataStatus.valueOf(fields[5]),
                                sourceName = fields[6],
                                sourceUrl = fields[7],
                                updatedAtEpochMillis = fields[8].toLong(),
                            ),
                        )
                    }
                    "R" -> {
                        // 9 campos: registros salvos antes do catálogo de builds.
                        require(fields.size == 9 || fields.size == 13)
                        recommendations += RecommendedLoadout(
                            id = fields[1],
                            name = fields[2],
                            weaponId = fields[3],
                            attachmentIds = decodeIds(fields[4]),
                            provenance = DataProvenance(
                                status = DataStatus.valueOf(fields[5]),
                                sourceName = fields[6],
                                sourceUrl = fields[7],
                                updatedAtEpochMillis = fields[8].toLong(),
                            ),
                            modes = fields.getOrNull(9)?.let(::decodeIds).orEmpty()
                                .mapTo(mutableSetOf()) { GameMode.valueOf(it) },
                            edition = fields.getOrNull(10)?.let(GameEdition::valueOf) ?: GameEdition.UNKNOWN,
                            gameVersion = fields.getOrNull(11).orEmpty(),
                            buildCode = fields.getOrNull(12).orEmpty(),
                        )
                    }
                    else -> throw IllegalArgumentException("Tipo de registro inválido.")
                }
            }
            require(headerFound)
            return ArsenalSnapshot(version, updatedAt, sourceName, weapons, attachments, recommendations)
        } catch (exception: IllegalArgumentException) {
            throw IOException("O catálogo local está inválido; nenhuma entrada foi removida.", exception)
        }
    }

    fun encodeLoadouts(loadouts: List<ArsenalLoadout>): String = loadouts.joinToString("\n") { loadout ->
        record(
            "L",
            loadout.id,
            loadout.name,
            loadout.weaponId,
            encodeIds(loadout.attachmentIds),
            loadout.isFavorite.toString(),
            loadout.updatedAtEpochMillis.toString(),
        )
    }

    fun decodeLoadouts(serialized: String): List<ArsenalLoadout> {
        try {
            return serialized.lineSequence().filter(String::isNotBlank).map { line ->
                val fields = parseRecord(line)
                require(fields.size == 7 && fields[0] == "L")
                ArsenalLoadout(
                    id = fields[1],
                    name = fields[2],
                    weaponId = fields[3],
                    attachmentIds = decodeIds(fields[4]),
                    isFavorite = fields[5].toBooleanStrict(),
                    updatedAtEpochMillis = fields[6].toLong(),
                )
            }.toList()
        } catch (exception: IllegalArgumentException) {
            throw IOException("Os loadouts locais estão inválidos; nenhuma entrada foi removida.", exception)
        }
    }

    fun encodeStringSet(values: Set<String>): String =
        values.sorted().joinToString("\n") { record("I", it) }

    fun decodeStringSet(serialized: String): Set<String> {
        try {
            return serialized.lineSequence().filter(String::isNotBlank).map { line ->
                val fields = parseRecord(line)
                require(fields.size == 2 && fields[0] == "I")
                fields[1]
            }.toSet()
        } catch (exception: IllegalArgumentException) {
            throw IOException("Os favoritos locais estão inválidos; nenhuma entrada foi removida.", exception)
        }
    }

    private fun record(vararg values: String): String =
        values.joinToString("\t") { value ->
            Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray(Charsets.UTF_8))
        }

    private fun parseRecord(line: String): List<String> = line.split('\t').map { encoded ->
        String(Base64.getUrlDecoder().decode(encoded), Charsets.UTF_8)
    }

    private fun encodeIds(values: Set<String>): String =
        values.sorted().joinToString(",") { value ->
            Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray(Charsets.UTF_8))
        }

    private fun decodeIds(serialized: String): Set<String> = if (serialized.isBlank()) {
        emptySet()
    } else {
        serialized.split(',').map { encoded ->
            String(Base64.getUrlDecoder().decode(encoded), Charsets.UTF_8)
        }.toSet()
    }

    private fun String.parseOptionalDouble(): Double? =
        if (isBlank()) null else toDoubleOrNull()?.takeIf(Double::isFinite)
            ?: throw IllegalArgumentException("Atributo numérico inválido.")

    private fun Double?.wire(): String = this?.toString().orEmpty()
}
