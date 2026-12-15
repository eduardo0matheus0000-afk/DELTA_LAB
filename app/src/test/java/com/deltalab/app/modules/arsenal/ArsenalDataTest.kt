package com.deltalab.app.modules.arsenal

import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ArsenalDataTest {
    @Test
    fun snapshotCodecPreservesProvenanceAndOptionalAttributes() {
        val source = DataProvenance(
            status = DataStatus.OUTDATED,
            sourceName = "Fonte: versão 1",
            sourceUrl = "https://example.test/data?x=a|b",
            updatedAtEpochMillis = 1234L,
        )
        val weapon = ArsenalWeapon(
            id = "weapon-1",
            name = "Registro local",
            category = WeaponCategory.ASSAULT_RIFLE,
            stats = WeaponStats(recoil = 12.5, accuracy = null, stability = 8.0, mobility = 4.0),
            provenance = source,
        )
        val attachment = ArsenalAttachment(
            id = "attachment-1",
            name = "Modificação",
            category = AttachmentCategory.SIGHT,
            compatibleWeaponIds = setOf(weapon.id, "weapon,with,commas"),
            provenance = source.copy(status = DataStatus.UNCONFIRMED),
        )
        val recommendation = RecommendedLoadout(
            id = "recommendation-1",
            name = "Build da fonte",
            weaponId = weapon.id,
            attachmentIds = setOf(attachment.id),
            provenance = source,
        )
        val snapshot = ArsenalSnapshot(
            version = 4,
            updatedAtEpochMillis = 5678L,
            sourceName = "Fonte do snapshot",
            weapons = listOf(weapon),
            attachments = listOf(attachment),
            recommendations = listOf(recommendation),
        )

        assertEquals(snapshot, ArsenalDataCodec.decodeSnapshot(ArsenalDataCodec.encodeSnapshot(snapshot)))
    }

    @Test
    fun loadoutsAndFavoritesRoundTripWithoutDroppingFields() {
        val loadout = ArsenalLoadout(
            id = "loadout-1",
            name = "Configuração local",
            weaponId = "weapon-1",
            attachmentIds = setOf("attachment-1", "attachment,2"),
            isFavorite = true,
            updatedAtEpochMillis = 9876L,
        )

        assertEquals(listOf(loadout), ArsenalDataCodec.decodeLoadouts(ArsenalDataCodec.encodeLoadouts(listOf(loadout))))
        assertEquals(
            setOf("weapon-1", "weapon-2"),
            ArsenalDataCodec.decodeStringSet(ArsenalDataCodec.encodeStringSet(setOf("weapon-1", "weapon-2"))),
        )
    }

    @Test
    fun malformedLocalDataFailsExplicitly() {
        assertThrows(IOException::class.java) { ArsenalDataCodec.decodeSnapshot("not-a-record") }
        assertThrows(IOException::class.java) { ArsenalDataCodec.decodeLoadouts("not-a-record") }
    }

    @Test
    fun searchCategoryAndFavoriteFiltersCompose() {
        val weapon = weapon("Alpha", WeaponCategory.ASSAULT_RIFLE)
        val other = weapon("Beta", WeaponCategory.PISTOL)
        val weapons = listOf(weapon, other)

        assertEquals(
            listOf(weapon),
            ArsenalCatalog.filter(weapons, "alp", WeaponCategory.ASSAULT_RIFLE, false, emptySet()),
        )
        assertEquals(emptyList<ArsenalWeapon>(), ArsenalCatalog.filter(weapons, "", null, true, emptySet()))
        assertEquals(
            listOf(other),
            ArsenalCatalog.filter(weapons, "", null, true, setOf(other.id)),
        )
    }

    @Test
    fun repositoryEditsAndDeletesLoadoutsAndRejectsOlderRemoteSnapshots() = runBlocking {
        val snapshotStore = MemorySnapshotStore()
        val loadoutStore = MemoryLoadoutStore()
        val repository = ArsenalRepository(
            snapshotStore,
            loadoutStore,
            RemoteArsenalDataSource { ArsenalSnapshot(version = 1) },
        )
        val initial = ArsenalLoadout(id = "loadout-1", name = "Original", weaponId = "w", attachmentIds = emptySet())
        repository.saveLoadout(initial)
        repository.saveLoadout(initial.copy(name = "Editado"))
        assertEquals("Editado", repository.loadouts().single().name)
        repository.deleteLoadout(initial.id)
        assertTrue(repository.loadouts().isEmpty())

        snapshotStore.value = ArsenalSnapshot(version = 2)
        assertThrows(IOException::class.java) { runBlocking { repository.refreshFromRemote() } }
        assertEquals(2L, repository.snapshot().version)
    }

    @Test
    fun missingRemoteSourceDoesNotReplaceOfflineSnapshot() = runBlocking {
        val snapshotStore = MemorySnapshotStore().apply { value = ArsenalSnapshot(version = 3) }
        val repository = ArsenalRepository(snapshotStore, MemoryLoadoutStore())
        assertThrows(IOException::class.java) { runBlocking { repository.refreshFromRemote() } }
        assertEquals(3L, repository.snapshot().version)
    }

    @Test
    fun remoteRefreshKeepsLocallyAddedRecordsAndAcceptsNewerVersion() = runBlocking {
        val localWeapon = weapon("Local", WeaponCategory.OTHER)
        val remoteWeapon = weapon("Remote", WeaponCategory.PISTOL)
        val snapshotStore = MemorySnapshotStore().apply {
            value = ArsenalSnapshot(version = 1, weapons = listOf(localWeapon))
        }
        val repository = ArsenalRepository(
            snapshotStore,
            MemoryLoadoutStore(),
            RemoteArsenalDataSource { ArsenalSnapshot(version = 2, weapons = listOf(remoteWeapon)) },
        )

        val refreshed = repository.refreshFromRemote()

        assertEquals(2L, refreshed.version)
        assertEquals(setOf(localWeapon.id, remoteWeapon.id), refreshed.weapons.map { it.id }.toSet())
    }

    private fun weapon(name: String, category: WeaponCategory) = ArsenalWeapon(
        id = name,
        name = name,
        category = category,
        provenance = DataProvenance(sourceName = "Teste", updatedAtEpochMillis = 0),
    )

    private class MemorySnapshotStore(var value: ArsenalSnapshot = ArsenalSnapshot()) : ArsenalSnapshotStore {
        private var base = ArsenalSnapshot()
        override fun readCatalogBase() = base
        override fun writeCatalogBase(snapshot: ArsenalSnapshot) {
            base = snapshot
        }
        override fun read(): ArsenalSnapshot = value
        override fun write(snapshot: ArsenalSnapshot) {
            value = snapshot
        }
    }

    private class MemoryLoadoutStore : ArsenalLoadoutStore {
        private var value = emptyList<ArsenalLoadout>()
        private var favorites = emptySet<String>()
        override fun readLoadouts() = value
        override fun writeLoadouts(loadouts: List<ArsenalLoadout>) {
            value = loadouts
        }
        override fun readFavoriteWeaponIds() = favorites
        override fun writeFavoriteWeaponIds(ids: Set<String>) {
            favorites = ids
        }
        private var buildFavorites = emptySet<String>()
        override fun readFavoriteBuildIds() = buildFavorites
        override fun writeFavoriteBuildIds(ids: Set<String>) {
            buildFavorites = ids
        }
    }
}
