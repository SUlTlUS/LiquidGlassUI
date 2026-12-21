package dev.liquidglass.coui.sample

import androidx.compose.ui.graphics.Color
import dev.liquidglass.coui.CouiComponentCategory
import dev.liquidglass.coui.CouiNativeComponentRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleDemoCatalogTest {
    @Test
    fun catalogCoversAll59DemosAnd69RegistryEntries() {
        assertEquals(59, SampleDemoCatalog.all.size)
        assertEquals(SampleDemoCatalog.all.size, SampleDemoCatalog.all.map { it.id }.toSet().size)

        val coveredCategories = SampleDemoCategory.entries.map { it.backingCategory }.toSet()
        assertEquals(CouiComponentCategory.entries.toSet(), coveredCategories)

        val registryKeys = CouiNativeComponentRegistry.entries.map { it.key }.toSet()
        val demoKeys = SampleDemoCatalog.all.flatMap { it.registryKeys }.toSet()
        assertEquals(registryKeys, demoKeys)

        for (info in CouiNativeComponentRegistry.entries) {
            assertNotNull("Missing demo for registry key ${info.key}", SampleDemoCatalog.findByRegistryKey(info.key))
        }
    }

    @Test
    fun searchMatchesNativeClassApiNameAndCounterpart() {
        val switchMatches = SampleDemoCatalog.search("COUISwitch")
        assertTrue(switchMatches.any { it.demo.id == "switch" })

        val navMatches = SampleDemoCatalog.search("FloatingNavigationBar")
        assertTrue(navMatches.any { it.demo.id == "floating_nav_bar" })

        val blankMatches = SampleDemoCatalog.search("   ")
        assertTrue(blankMatches.isEmpty())
    }

    @Test
    fun routeSerializationRoundTrips() {
        val routes = listOf(
            SampleRoute.Main,
            SampleRoute.Category("buttons"),
            SampleRoute.Demo("floating_nav_bar"),
            SampleRoute.SingleItemCatalog,
            SampleRoute.SingleItemDetail("coui-slider"),
            SampleRoute.MappingSubPage("registry"),
            SampleRoute.Gallery,
            SampleRoute.About,
        )
        for (route in routes) {
            assertEquals(route, SampleRoute.decode(route.encode()))
        }
    }

    @Test
    fun rootTabsAndDeepLinksAlignWithAndroidSample() {
        assertEquals(listOf("组件", "说明", "设置"), SampleMainTab.entries.map { it.label })
        assertEquals(
            listOf(SampleRoute.Main, SampleRoute.Category("selection"), SampleRoute.Demo("switch")),
            resolveInitialRoutes("switch"),
        )
        assertEquals(
            listOf(SampleRoute.Main, SampleRoute.Gallery),
            resolveInitialRoutes("gallery"),
        )
    }

    @Test
    fun colorModesAndLightDarkPalettesResolveDistinctCouiTokens() {
        assertFalse(SampleColorMode.System.isDark(systemDark = false))
        assertTrue(SampleColorMode.System.isDark(systemDark = true))
        assertFalse(SampleColorMode.Light.isDark(systemDark = true))
        assertTrue(SampleColorMode.Dark.isDark(systemDark = false))

        val light = SamplePalette.forDark(dark = false)
        val dark = SamplePalette.forDark(dark = true)
        assertFalse(light.dark)
        assertTrue(dark.dark)
        assertEquals(Color(0xFFF0F1F2), light.pageBg)
        assertEquals(Color.Black, dark.pageBg)
        assertEquals(Color.White, light.cardBg)
        assertEquals(Color(0x1AFFFFFF), dark.cardBg)
        assertEquals(Color(0xE6000000), light.labelPrimary)
        assertEquals(Color(0xE6FFFFFF), dark.labelPrimary)
        assertNotEquals(light.pageBg, dark.pageBg)
        assertNotEquals(light.cardBg, dark.cardBg)
        assertNotEquals(light.labelPrimary, dark.labelPrimary)
    }
}
