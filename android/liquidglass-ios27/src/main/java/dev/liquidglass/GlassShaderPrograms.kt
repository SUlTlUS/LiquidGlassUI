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

import android.content.Context
import android.graphics.RuntimeShader
import android.util.Log
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Immutable source is shared; each pane owns its mutable shader uniforms. */
@androidx.annotation.RequiresApi(33)
internal object GlassShaderPrograms {
    const val Control = "shaders/glass_control_highlight.agsl"
    private val sources = ConcurrentHashMap<String, String>()
    private val prepared = ConcurrentHashMap<String, RuntimeShader>()
    // The dock has two visible surfaces. Never share their mutable uniforms.
    private val preparedDockControls = ConcurrentLinkedQueue<RuntimeShader>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var started = false

    @Synchronized
    fun prepare(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        scope.launch {
            runCatching { create(app, Control) }.onSuccess {
                prepared.putIfAbsent(Control, it)
            }.onFailure { Log.e("LiquidGlass27", "Shader preparation failed: $Control", it) }
            repeat(2) {
                runCatching { create(app, Control) }
                    .onSuccess { preparedDockControls.add(it) }
                    .onFailure { Log.e("LiquidGlass27", "Dock shader preparation failed", it) }
            }
        }
    }

    fun obtain(context: Context, asset: String): RuntimeShader =
        prepared.remove(asset) ?: create(context, asset)

    /** Dedicated owners for the dock's two original corner-geometry surfaces. */
    fun obtainDockControl(context: Context): RuntimeShader =
        preparedDockControls.poll() ?: create(context, Control)

    private fun create(context: Context, asset: String): RuntimeShader = RuntimeShader(
        sources.computeIfAbsent(asset) {
            context.assets.open(it).bufferedReader().use { reader -> reader.readText() }
        },
    )
}
