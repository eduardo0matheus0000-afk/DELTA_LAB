package com.deltalab.app.modules.arsenal

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    private val bundled = CatalogFile.parse(
        listOf("src/main/assets/catalog.tsv", "app/src/main/assets/catalog.tsv")
            .map(::File).first { it.exists() }.readText(),
    )

    @Test
    fun bundledFileIsConsistentAndNothingIsConfirmed() {
        val weaponIds = bundled.weapons.map { it.id }.toSet()
        val codes = bundled.recommendations.map { it.buildCode }.filter { it.isNotBlank() }

        assertEquals(codes.size, codes.toSet().size)
        assertEquals(bundled.weapons.size, bundled.weapons.map { it.name.lowercase() }.toSet().size)
        bundled.recommendations.forEach { build ->
            assertTrue(build.weaponId in weaponIds)
            assertEquals(DataStatus.UNCONFIRMED, build.provenance.status)
            assertFalse(BuildCatalog.hasConfirmedCode(build))
            assertTrue(build.buildCode.isNotBlank() || build.attachmentIds.isNotEmpty())
        }
        assertEquals(6, bundled.recommendations.count { it.edition == GameEdition.GARENA_MOBILE })
    }

    @Test
    fun highlightedCodePrefersGarenaAndSkipsRetiredOnes() {
        val weaponId = "bundled-weapon-m4a1"
        val best = BuildCatalog.bestCode(weaponId, bundled)
        assertEquals(GameEdition.GARENA_MOBILE, best?.edition)

        val retired = bundled.copy(
            recommendations = bundled.recommendations.map {
                if (it.id == best?.id) {
                    it.copy(provenance = it.provenance.copy(status = DataStatus.OUTDATED))
                } else {
                    it
                }
            },
        )
        assertTrue(BuildCatalog.bestCode(weaponId, retired)?.id != best?.id)
    }

    @Test
    fun fileCanRetireACodeButNeverConfirmIt() {
        val base = "V\t3\nS\ts\tFonte\thttps://example.test\t2026-12-15\nW\tw\tArma\tOTHER\ts\n" +
            "B\tb\tw\tBuild\tWARFARE\tUNKNOWN\tX\ts\t"

        val retired = CatalogFile.parse(base + "\tOUTDATED").recommendations.single()

        assertEquals(DataStatus.OUTDATED, retired.provenance.status)
        assertThrows(IOException::class.java) { CatalogFile.parse(base + "\tCONFIRMED") }
    }

    @Test
    fun invalidFilesAreRejected() {
        assertThrows(IOException::class.java) { CatalogFile.parse("") }
        assertThrows(IOException::class.java) { CatalogFile.parse("<html>404</html>") }
        assertThrows(IOException::class.java) { CatalogFile.parse("V\t3\nW\ta\tb\tOTHER\tsem-fonte") }
    }

    @Test
    fun updateRefreshesUntouchedRecordsAndKeepsUserEdits() {
        val first = CatalogMerge.merge(ArsenalSnapshot(), ArsenalSnapshot(), bundled)
        val (edited, untouched) = first.merged.recommendations
        val local = first.merged.copy(
            recommendations = first.merged.recommendations.map {
                if (it.id == edited.id) it.copy(name = "Testada por mim") else it
            },
        )
        val next = bundled.copy(
            version = bundled.version + 1,
            recommendations = bundled.recommendations.map { it.copy(name = it.name + " novo") },
        )

        val merged = CatalogMerge.merge(local, first.base, next).merged.recommendations.associateBy { it.id }

        assertEquals("Testada por mim", merged.getValue(edited.id).name)
        assertEquals(untouched.name + " novo", merged.getValue(untouched.id).name)
        assertEquals(bundled.recommendations.size, merged.size)
    }

    @Test
    fun reusesWeaponAlreadyRegisteredByTheUser() {
        val mine = ArsenalWeapon(
            id = "user-m4",
            name = "m4a1",
            category = WeaponCategory.OTHER,
            provenance = DataProvenance(sourceName = "Eu", updatedAtEpochMillis = 0),
        )

        val merged = CatalogMerge.merge(ArsenalSnapshot(weapons = listOf(mine)), ArsenalSnapshot(), bundled).merged

        assertEquals(mine, merged.weapons.single { it.name.equals("M4A1", ignoreCase = true) })
        assertTrue(merged.recommendations.any { it.weaponId == "user-m4" })
        assertTrue(merged.attachments.single { it.name == "Folding Grip" }.compatibleWeaponIds == setOf("user-m4"))
    }
}
