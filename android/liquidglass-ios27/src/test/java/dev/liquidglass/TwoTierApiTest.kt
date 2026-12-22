package dev.liquidglass

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class TwoTierApiTest {
    private fun mainFile(name: String): String =
        File("src/main/java/dev/liquidglass/$name").readText()

    @Test
    fun highLevelBackdropHandleAndLowLevelProviderCoexist() {
        val backdrop = mainFile("GlassBackdrop.kt")
        assertTrue(backdrop.contains("class GlassBackdropState"))
        assertTrue(backdrop.contains("fun rememberGlassBackdropState()"))
        assertTrue(backdrop.contains("fun Modifier.glassBackdropSource("))
        assertTrue(backdrop.contains("fun GlassBackdropScope("))
        assertTrue(backdrop.contains("fun GlassBackdropProvider(backdrop: Backdrop"))
        assertTrue(backdrop.contains("fun currentGlassBackdrop(): Backdrop?"))
    }

    @Test
    fun highLevelMenuButtonWrapsAnchorAndMorphMenu() {
        val menuButton = mainFile("GlassMenuButton.kt")
        assertTrue(menuButton.contains("fun GlassMenuButton("))
        assertTrue(menuButton.contains("rememberGlassPopupAnchor()"))
        assertTrue(menuButton.contains("GlassMorphMenu("))
    }

    @Test
    fun overlaysDefaultDarkThemeToGlassTheme() {
        assertTrue(mainFile("GlassDialog.kt").contains("dark: Boolean = isGlassDarkTheme()"))
        assertTrue(mainFile("GlassModal.kt").contains("dark: Boolean = isGlassDarkTheme()"))
        assertTrue(mainFile("GlassModalSurface.kt").contains("dark: Boolean = isGlassDarkTheme()"))
        assertTrue(mainFile("GlassPopup.kt").contains("dark: Boolean = isGlassDarkTheme()"))
        assertTrue(mainFile("GlassMenu.kt").contains("dark: Boolean = isGlassDarkTheme()"))
    }

    @Test
    fun internalFragmentsStayHiddenWhileLowLevelEscapeHatchRemainsPublic() {
        assertTrue(mainFile("Ios26FusionGroup.kt").contains("internal fun Ios26FusionGroup("))
        assertTrue(mainFile("GlassGeometry.kt").contains("internal object GlassMotion"))
        assertTrue(mainFile("GlassRenderer.kt").contains("fun GlassPane("))
    }
}
