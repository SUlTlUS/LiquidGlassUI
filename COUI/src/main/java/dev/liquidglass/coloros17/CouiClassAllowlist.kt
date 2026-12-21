package dev.liquidglass.coloros17

/** Restricts dynamic class loading to verified COUI and foreign AndroidX Preference classes. */
object CouiClassAllowlist {
    private val prefixes = listOf("com.coui.appcompat.", "androidx.preference.")

    fun isAllowed(className: String): Boolean {
        if (className.isBlank() || className.contains("..")) return false
        if (className.any { it.isWhitespace() }) return false
        return prefixes.any { className.startsWith(it) }
    }
}
