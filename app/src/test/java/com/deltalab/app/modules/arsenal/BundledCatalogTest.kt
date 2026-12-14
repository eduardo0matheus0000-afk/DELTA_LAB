package com.deltalab.app.modules.arsenal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BundledCatalogTest {
    @Test
    fun bundledCodesAreGarenaAndNothingIsPresentedAsConfirmed() {
        val snapshot = BundledCatalog.snapshot
        val builds = snapshot.recommendations.filter { it.buildCode.isNotBlank() }

        assertEquals(6, builds.size)
        assertEquals(6, builds.map { it.buildCode }.toSet().size)
        builds.forEach { build ->
            assertEquals(GameEdition.GARENA_MOBILE, build.edition)
            assertEquals(DataStatus.UNCONFIRMED, build.provenance.status)
            assertFalse(BuildCatalog.hasConfirmedCode(build))
            assertTrue(build.provenance.sourceUrl.startsWith("https://"))
        }
    }

    @Test
    fun attachmentReferencesStaySeparateFromCodesAndUnverified() {
        val snapshot = BundledCatalog.snapshot
        val references = snapshot.recommendations.filter { it.attachmentIds.isNotEmpty() }

        assertEquals(7, references.size)
        references.forEach { build ->
            assertEquals("", build.buildCode)
            assertEquals(GameEdition.UNKNOWN, build.edition)
            assertEquals(DataStatus.UNCONFIRMED, build.provenance.status)
            assertEquals(BuildCompatibility.UNVERIFIED, BuildCatalog.compatibility(build, snapshot))
        }
    }

    @Test
    fun mergeIsIdempotentAndKeepsUserEdits() {
        val once = BundledCatalog.mergeInto(ArsenalSnapshot())
        val edited = once.copy(recommendations = once.recommendations.map { it.copy(name = "Minha") })

        assertEquals(once, BundledCatalog.mergeInto(once))
        assertEquals(edited, BundledCatalog.mergeInto(edited))
    }

    @Test
    fun mergeReusesWeaponAlreadyRegisteredByTheUser() {
        val mine = ArsenalWeapon(
            id = "user-m4",
            name = "m4a1",
            category = WeaponCategory.OTHER,
            provenance = DataProvenance(sourceName = "Eu", updatedAtEpochMillis = 0),
        )

        val merged = BundledCatalog.mergeInto(ArsenalSnapshot(weapons = listOf(mine)))

        assertEquals(6, merged.weapons.size)
        assertEquals(mine, merged.weapons.single { it.name.equals("M4A1", ignoreCase = true) })
        assertEquals("user-m4", merged.recommendations.single { it.id == "bundled-build-m4a1-warfare" }.weaponId)
        assertTrue(
            merged.attachments.single { it.name == "Folding Grip" }.compatibleWeaponIds == setOf("user-m4"),
        )
    }
}
