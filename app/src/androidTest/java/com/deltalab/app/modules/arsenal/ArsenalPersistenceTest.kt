package com.deltalab.app.modules.arsenal

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArsenalPersistenceTest {
    @Test
    fun savedLoadoutsAndFavoritesSurviveStoreRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = context.getSharedPreferences("arsenal_persistence_test", 0)
        preferences.edit().clear().commit()
        try {
            val firstStore = SharedPreferencesArsenalStore(preferences)
            val repository = ArsenalRepository(firstStore, firstStore)
            val weapon = ArsenalWeapon(
                id = "weapon-1",
                name = "Registro persistido",
                category = WeaponCategory.OTHER,
                provenance = DataProvenance(
                    status = DataStatus.UNCONFIRMED,
                    sourceName = "Fonte informada pelo usuário",
                    updatedAtEpochMillis = 123L,
                ),
            )
            repository.saveSnapshot(ArsenalSnapshot(version = 2, weapons = listOf(weapon)))
            val loadout = ArsenalLoadout(
                id = "persisted-loadout",
                name = "Teste de persistência",
                weaponId = "weapon-1",
                attachmentIds = setOf("attachment-1"),
                isFavorite = true,
                updatedAtEpochMillis = 123L,
            )
            repository.saveLoadout(loadout)
            repository.setWeaponFavorite("weapon-1", true)

            val reopenedStore = SharedPreferencesArsenalStore(preferences)
            val reopenedRepository = ArsenalRepository(reopenedStore, reopenedStore)
            assertEquals(weapon, reopenedRepository.snapshot().weapons.single())
            assertEquals(2L, reopenedRepository.snapshot().version)
            assertEquals(listOf(loadout), reopenedRepository.loadouts())
            assertEquals(setOf("weapon-1"), reopenedRepository.favoriteWeaponIds())

            reopenedRepository.deleteLoadout(loadout.id)
            assertTrue(reopenedRepository.loadouts().isEmpty())
        } finally {
            preferences.edit().clear().commit()
        }
    }
}
