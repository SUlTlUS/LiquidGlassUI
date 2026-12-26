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

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.node.*
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize

/** Compose pointer input with a hit margin, without changing layout or anchors. */
internal fun Modifier.expandedTouchInput(expansion: Dp, vararg keys: Any?,
    shareWithSiblings: Boolean = false,
    handler: PointerInputEventHandler): Modifier = then(ExpandedInput(expansion, keys.toList(), shareWithSiblings, handler))

private data class ExpandedInput(val expansion: Dp, val keys: List<Any?>, val share: Boolean,
    val handler: PointerInputEventHandler) : ModifierNodeElement<ExpandedInputNode>() {
    override fun create() = ExpandedInputNode(expansion, keys, share, handler)
    override fun update(node: ExpandedInputNode) {
        node.expansion = expansion
        node.share = share
        if (node.keys != keys) {
            node.keys = keys
            node.input.pointerInputEventHandler = handler
            node.input.resetPointerInputHandler()
        }
    }
    override fun InspectorInfo.inspectableProperties() { name = "expandedTouchInput" }
}

private class ExpandedInputNode(var expansion: Dp, var keys: List<Any?>, var share: Boolean, handler: PointerInputEventHandler) :
    DelegatingNode(), PointerInputModifierNode {
    val input = delegate(SuspendingPointerInputModifierNode(handler))
    override fun sharePointerInputWithSiblings() = share
    override val touchBoundsExpansion: TouchBoundsExpansion get() {
        val margin = with(requireDensity()) { expansion.roundToPx() }
        return TouchBoundsExpansion.Absolute(margin, margin, margin, margin)
    }
    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) =
        input.onPointerEvent(pointerEvent, pass, bounds)
    override fun onCancelPointerInput() = input.onCancelPointerInput()
}
