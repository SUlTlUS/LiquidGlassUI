/*
 * Copyright (C) 2024-2026 chen08209 and FlClash contributors
 * Copyright (C) 2026 LiquidGlassUI contributors
 *
 * Adapted and modified from FlClash (commit 7fd417fb9a9a277c6a9339a8ac87f907df7c25f7), 2026.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * See LICENSE in the module root for full license text.
 */

package dev.liquidglass

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Route lifetime and reversal snapshot share one owner across the menu layers. */
internal class MenuRouteState(initiallyExpanded: Boolean) {
    var mounted by mutableStateOf(initiallyExpanded)
    var returning by mutableStateOf(false)
    var closingFrom by mutableFloatStateOf(1f)
    var closingStartFrame by mutableStateOf<MenuMorphFrame?>(null)
    // Draw-phase snapshot for reversal; this is not an observable UI input.
    var lastRenderedFrame: MenuMorphFrame? = null
    var pendingAction by mutableStateOf<(() -> Unit)?>(null)
}
