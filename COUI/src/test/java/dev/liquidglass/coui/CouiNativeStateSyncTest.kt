package dev.liquidglass.coui

import dev.liquidglass.coloros17.CouiClassAllowlist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CouiNativeStateSyncTest {
    @Test fun classAllowlistAcceptsOnlyCouiAndPreferencePackages() {
        assertTrue(CouiClassAllowlist.isAllowed("com.coui.appcompat.button.COUIButton"))
        assertTrue(CouiClassAllowlist.isAllowed("androidx.preference.PreferenceViewHolder"))
        assertFalse(CouiClassAllowlist.isAllowed(""))
        assertFalse(CouiClassAllowlist.isAllowed("java.lang.Runtime"))
        assertFalse(CouiClassAllowlist.isAllowed("dalvik.system.DexClassLoader"))
        assertFalse(CouiClassAllowlist.isAllowed("android.app.ActivityThread"))
        assertFalse(CouiClassAllowlist.isAllowed("com.coui.appcompat..Bad"))
        assertFalse(CouiClassAllowlist.isAllowed("com.coui.appcompat.Bad Class"))
    }

    @Test fun nativeConstantsMatchColorOs17Definitions() {
        assertEquals(0, CouiCheckState.Unchecked.nativeValue)
        assertEquals(1, CouiCheckState.Indeterminate.nativeValue)
        assertEquals(2, CouiCheckState.Checked.nativeValue)
        assertEquals(CouiCheckState.Checked, CouiCheckState.fromNative(2))
        assertEquals(CouiCheckState.Unchecked, CouiCheckState.fromNative(99))

        assertEquals(0, CouiLoadingSize.Small.nativeType)
        assertEquals(1, CouiLoadingSize.Medium.nativeType)
        assertEquals(2, CouiLoadingSize.Large.nativeType)

        assertEquals(0, CouiInstallProgressState.Default.nativeValue)
        assertEquals(1, CouiInstallProgressState.Downloading.nativeValue)
        assertEquals(2, CouiInstallProgressState.Paused.nativeValue)
        assertEquals(3, CouiInstallProgressState.Failed.nativeValue)
        assertEquals(4, CouiInstallProgressState.Gift.nativeValue)

        assertEquals(0, CouiRedDotMode.None.nativeValue)
        assertEquals(1, CouiRedDotMode.DotOnly.nativeValue)
        assertEquals(2, CouiRedDotMode.WithNumber.nativeValue)
        assertEquals(3, CouiRedDotMode.NavigationNumber.nativeValue)
        assertEquals(4, CouiRedDotMode.DotOnlyStroke.nativeValue)
        assertEquals(5, CouiRedDotMode.WithNumberStroke.nativeValue)
    }
}
