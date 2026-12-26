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

/**
 * Source ordering for nested Sketch backdrops. The source for the next pane
 * includes only background and ALREADY PAINTED popup depths. In particular,
 * the active level's own recording is never an input (a RenderThread cycle).
 *
 * [nestedIndex] is 0 for the third-level popup, 1 for the fourth, etc.
 * When [first] is null, this produces the source of the second-level popup.
 */
internal fun <T : Any> precedingSketchLayers(
    background: T,
    root: T,
    first: T?,
    nested: List<T>,
    nestedIndex: Int,
): List<T> {
    require(nestedIndex in 0..nested.size)
    return buildList {
        add(background)
        add(root)
        if (first != null) add(first)
        addAll(nested.take(nestedIndex))
    }
}
