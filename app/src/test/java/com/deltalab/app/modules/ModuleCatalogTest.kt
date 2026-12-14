package com.deltalab.app.modules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ModuleCatalogTest {
    @Test
    fun catalogContainsEveryPlannedModuleWithUniqueRoutes() {
        assertEquals(8, ModuleCatalog.modules.size)
        assertEquals(ModuleCatalog.modules.size, ModuleCatalog.modules.map { it.route }.toSet().size)
        assertEquals(
            setOf(
                "apk-analyzer", "game-engineering", "aim-lab", "esp-lab",
                "memory-lab", "combat-lab", "weapon-lab", "research-center"
            ),
            ModuleCatalog.modules.map { it.route }.toSet()
        )
    }

    @Test
    fun apkAnalyzerIsPartialAndOtherModulesAreInDevelopment() {
        assertEquals(listOf("apk-analyzer"), ModuleCatalog.modules
            .filter { it.availability == ModuleAvailability.PARTIAL }
            .map { it.route })
        assertEquals(7, ModuleCatalog.modules.count { it.availability == ModuleAvailability.IN_DEVELOPMENT })
        assertEquals(0, ModuleCatalog.modules.count { it.availability == ModuleAvailability.AVAILABLE })
    }

    @Test
    fun routeLookupReturnsMatchingModuleAndRejectsUnknownRoutes() {
        assertEquals("Weapon Lab", ModuleCatalog.find("weapon-lab")?.title)
        assertNotNull(ModuleCatalog.find("apk-analyzer"))
        assertNull(ModuleCatalog.find("not-a-module"))
    }
}
