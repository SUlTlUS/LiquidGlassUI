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

import androidx.compose.ui.graphics.Color

/** Physical ordering, independent of composition order/RTL. Shader capacity is six. */
internal fun gooButtonSamplingKey(backdrop: Any?, style: GlassStyle): Any = backdrop ?: style

/** Equal adjacent overlays also cover their neck, even in a mixed-color batch. */
internal fun gooTintRuns(tints: List<Color>): List<IntRange> {
    if (tints.isEmpty()) return emptyList()
    val runs = mutableListOf<IntRange>()
    var start = 0
    for (i in 1 until tints.size) {
        if (tints[i] != tints[i - 1]) {
            runs.add(start until i)
            start = i
        }
    }
    runs.add(start until tints.size)
    return runs
}

internal fun <T> gooButtonBatches(pills: List<GlassPill>, materials: List<T>): List<List<Int>> {
    require(pills.size == materials.size)
    val rows = mutableListOf<MutableList<Int>>()
    for (index in pills.indices.sortedWith(compareBy({ pills[it].centerY }, { pills[it].centerX }))) {
        val row = rows.firstOrNull { candidate ->
            candidate.all { GlassMotion.inSameRow(pills[it], pills[index]) }
        }
        if (row == null) rows.add(mutableListOf(index)) else row.add(index)
    }
    return rows.flatMap { row ->
        val batches = mutableListOf<MutableList<Int>>()
        for (index in row.sortedBy { pills[it].centerX }) {
            val last = batches.lastOrNull()
            if (last == null || last.size == 6 || materials[last.last()] != materials[index]) {
                batches.add(mutableListOf(index))
            } else last.add(index)
        }
        batches
    }
}
