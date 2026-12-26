/*
 * Copyright 2025 Kyant
 * Modifications Copyright (c) 2026 LiquidGlassUI contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Modified from Kyant0/AndroidLiquidGlass (package renamed to
 * dev.liquidglass.* and adapted for LiquidGlassUI, 2026).
 */

package dev.liquidglass.backdrop.highlight

import android.graphics.RenderEffect
import dev.liquidglass.backdrop.BackdropEffectScope

fun BackdropEffectScope.effect(effect: RenderEffect) {
    val currentEffect = renderEffect
    renderEffect =
        if (currentEffect != null) {
            RenderEffect.createChainEffect(effect, currentEffect)
        } else {
            effect
        }
}

fun BackdropEffectScope.effect(effect: androidx.compose.ui.graphics.RenderEffect) {
    effect(effect.asAndroidRenderEffect())
}
