package dev.liquidglass.coloros17

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorOs17RomPolicyTest {
    @Test fun marketingVersionIsNotAndroidApiOrOplusSdk() {
        for (version in listOf("V17.0", "17.0.0", "ColorOS 17.0", "  V17.1  "))
            assertTrue(version, ColorOs17RomPolicy.isColorOs17(version, ""))
        for (version in listOf("", "V16.0", "V18.0", "V170.0", "40", "Android 17"))
            assertFalse(version, ColorOs17RomPolicy.isColorOs17(version, ""))
        assertTrue(ColorOs17RomPolicy.isColorOs17("", "V17.0"))
        assertFalse(ColorOs17RomPolicy.isColorOs17("V16.0", "V17.0"))
    }
}
