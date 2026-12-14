package com.deltalab.modules.features

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureCatalogTest {
    @Test
    fun catalogContainsNineDistinctDestinationsWithHonestAvailability() {
        assertEquals(9, FeatureCatalog.modules.size)
        assertEquals(9, FeatureCatalog.modules.map { it.id }.toSet().size)
        assertEquals(6, FeatureCatalog.modules.count { it.status == ModuleStatus.IN_DEVELOPMENT })
        assertEquals(ModuleStatus.PARTIAL, FeatureCatalog.find("weapon-lab")?.status)
        assertEquals(ModuleStatus.AVAILABLE, FeatureCatalog.find("settings")?.status)
        assertEquals(ModuleStatus.AVAILABLE, FeatureCatalog.find("apk-analyzer")?.status)
        assertTrue(FeatureCatalog.modules.all { it.title.isNotBlank() && it.summary.isNotBlank() })
    }

    @Test
    fun lookupReturnsMatchingModuleAndRejectsUnknownIds() {
        assertEquals("APK Analyzer", FeatureCatalog.find("apk-analyzer")?.title)
        assertNotNull(FeatureCatalog.find("research-center"))
        assertNull(FeatureCatalog.find("not-a-module"))
    }

    @Test
    fun gameModuleListExcludesResearchAndSettingsDestinations() {
        assertEquals(7, FeatureCatalog.gameModules.size)
        assertFalse(FeatureCatalog.gameModules.any { it.id == "research-center" || it.id == "settings" })
    }
}
