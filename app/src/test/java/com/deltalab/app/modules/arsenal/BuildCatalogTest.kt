package com.deltalab.app.modules.arsenal

import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildCatalogTest {
    private val source = DataProvenance(
        status = DataStatus.CONFIRMED,
        sourceName = "Fonte de teste",
        sourceUrl = "https://example.test/build",
        updatedAtEpochMillis = 1L,
    )
    private val weapon = ArsenalWeapon("w", "Arma teste", WeaponCategory.OTHER, provenance = source)
    private val sight = ArsenalAttachment("a", "Mira teste", AttachmentCategory.SIGHT, setOf("w"), source)
    private val build = RecommendedLoadout(
        id = "b",
        name = "Build teste",
        weaponId = "w",
        attachmentIds = setOf("a"),
        provenance = source,
        modes = setOf(GameMode.WARFARE),
        edition = GameEdition.GARENA_MOBILE,
        gameVersion = "0.0-teste",
        buildCode = "CODIGO-FICTICIO",
    )
    private val snapshot = ArsenalSnapshot(
        weapons = listOf(weapon),
        attachments = listOf(sight),
        recommendations = listOf(build),
    )

    @Test
    fun buildFieldsSurviveCodecRoundTrip() {
        assertEquals(snapshot, ArsenalDataCodec.decodeSnapshot(ArsenalDataCodec.encodeSnapshot(snapshot)))
    }

    @Test
    fun legacyNineFieldRecommendationStillLoads() {
        fun record(vararg values: String) = values.joinToString("\t") {
            Base64.getUrlEncoder().withoutPadding().encodeToString(it.toByteArray())
        }
        val legacy = record("S", "0", "", "Local") + "\n" +
            record("R", "old", "Antiga", "w", "", "UNCONFIRMED", "Fonte", "", "1")

        val loaded = ArsenalDataCodec.decodeSnapshot(legacy).recommendations.single()

        assertEquals("Antiga", loaded.name)
        assertEquals(GameEdition.UNKNOWN, loaded.edition)
        assertTrue(loaded.modes.isEmpty())
        assertEquals("", loaded.buildCode)
    }

    @Test
    fun filtersKeepEditionsAndModesSeparate() {
        fun ids(filter: BuildFilter, favorites: Set<String> = emptySet()) =
            BuildCatalog.filter(snapshot, filter, favorites).map { it.id }

        assertEquals(listOf("b"), ids(BuildFilter(query = "arma", edition = GameEdition.GARENA_MOBILE)))
        assertEquals(emptyList<String>(), ids(BuildFilter(edition = GameEdition.GLOBAL_MOBILE)))
        assertEquals(emptyList<String>(), ids(BuildFilter(mode = GameMode.OPERATIONS)))
        assertEquals(emptyList<String>(), ids(BuildFilter(favoritesOnly = true)))
        assertEquals(listOf("b"), ids(BuildFilter(favoritesOnly = true, weaponId = "w"), setOf("b")))
    }

    @Test
    fun compatibilityIsNeverPresumed() {
        fun check(attachment: ArsenalAttachment?) =
            BuildCatalog.compatibility(build, snapshot.copy(attachments = listOfNotNull(attachment)))

        assertEquals(BuildCompatibility.COMPATIBLE, check(sight))
        assertEquals(BuildCompatibility.UNVERIFIED, check(sight.copy(compatibleWeaponIds = emptySet())))
        assertEquals(BuildCompatibility.INCOMPATIBLE, check(sight.copy(compatibleWeaponIds = setOf("x"))))
        assertEquals(BuildCompatibility.INCOMPATIBLE, check(null))
    }

    @Test
    fun confirmedCodeRequiresEditionVersionAndSourceLink() {
        assertTrue(BuildCatalog.hasConfirmedCode(build))
        assertNull(BuildCatalog.validate(build))
        assertFalse(BuildCatalog.hasConfirmedCode(build.copy(gameVersion = "")))
        assertFalse(BuildCatalog.hasConfirmedCode(build.copy(edition = GameEdition.UNKNOWN)))
        assertFalse(BuildCatalog.hasConfirmedCode(build.copy(provenance = source.copy(sourceUrl = ""))))
        assertNotNull(BuildCatalog.validate(build.copy(gameVersion = "")))
        assertNotNull(BuildCatalog.validate(build.copy(edition = GameEdition.UNKNOWN)))
    }
}
