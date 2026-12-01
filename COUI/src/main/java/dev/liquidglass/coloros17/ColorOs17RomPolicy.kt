package dev.liquidglass.coloros17

/** Marketing ROM version and Oplus SDK level are different version domains. */
object ColorOs17RomPolicy {
    fun isColorOs17(oplusRom: String, oppoRom: String): Boolean {
        val version = oplusRom.trim().ifEmpty { oppoRom.trim() }
        return Regex("^(?:ColorOS\\s*)?[vV]?17(?:\\.|$)", RegexOption.IGNORE_CASE)
            .containsMatchIn(version)
    }
}
