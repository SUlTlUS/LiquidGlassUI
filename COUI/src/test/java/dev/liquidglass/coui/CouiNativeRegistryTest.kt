package dev.liquidglass.coui

import dev.liquidglass.coloros17.CouiClassAllowlist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CouiNativeRegistryTest {
    @Test fun registryCoversAllCategoriesWithUniqueKeysAndAllowedClasses() {
        val entries = CouiNativeComponentRegistry.entries
        assertEquals(entries.size, entries.map { it.key }.distinct().size)
        assertTrue(entries.size >= 55)
        for (category in CouiComponentCategory.entries) {
            assertTrue("Missing entries for $category", CouiNativeComponentRegistry.byCategory(category).isNotEmpty())
        }
        for (entry in entries) {
            assertTrue(entry.key.startsWith("coui-"))
            assertTrue(entry.composableName.isNotBlank())
            assertTrue(entry.suqi8Counterpart.isNotBlank())
            assertTrue("Disallowed class ${entry.nativeClassName}", CouiClassAllowlist.isAllowed(entry.nativeClassName))
            assertTrue(entry.nativeClassName.startsWith("com.coui.appcompat."))
            assertTrue(entry.sourcePath.endsWith(".java"))
            assertNotNull(CouiNativeComponentRegistry.find(entry.key))
        }
    }
}
