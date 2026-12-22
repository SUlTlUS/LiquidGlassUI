package dev.liquidglass.view

import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.view.View
import androidx.annotation.ColorInt
import androidx.annotation.RequiresApi
import dev.liquidglass.backdrop.DefaultHighlightShaderString
import dev.liquidglass.backdrop.RoundedRectRefractionShaderString
import dev.liquidglass.backdrop.RoundedRectRefractionWithDispersionShaderString
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.pow

/**
 * Optical parameters for applying LiquidGlass directly to a native Android [View] or `RenderNode`
 * via [RenderEffect] — designed for SystemUI / system-app hooks without requiring Jetpack Compose.
 */
data class GlassViewStyle(
    val blurRadiusDp: Float = 2.5f,
    val refractionHeightDp: Float = 12f,
    val refractionAmountDp: Float = 24f,
    /** Negative means capsule (min(width, height) / 2). */
    val cornerRadiusDp: Float = -1f,
    val depthEffect: Boolean = false,
    val chromaticAberration: Boolean = false,
    val saturation: Float = 1.5f,
    val brightnessMultiplier: Float = 1f,
    @param:ColorInt val highlightColor: Int = 0x80FFFFFF.toInt(),
    val highlightAngleDeg: Float = 45f,
    val highlightFalloff: Float = 1f,
) {
    companion object {
        /** Balanced iOS 26 style preset (vibrancy + subtle specular highlight). */
        fun ios26(dark: Boolean = false): GlassViewStyle = GlassViewStyle(
            blurRadiusDp = 2f,
            refractionHeightDp = 12f,
            refractionAmountDp = 24f,
            cornerRadiusDp = -1f,
            depthEffect = false,
            chromaticAberration = false,
            saturation = if (dark) 1.6f else 1.5f,
            brightnessMultiplier = 1f,
            highlightColor = if (dark) 0x73FFFFFF.toInt() else 0x8CFFFFFF.toInt(),
        )

        /** Balanced iOS 27 style preset (matches Sketch regular glass material). */
        fun ios27(dark: Boolean = false): GlassViewStyle = GlassViewStyle(
            blurRadiusDp = 2.5f,
            refractionHeightDp = 12f,
            refractionAmountDp = 24f,
            cornerRadiusDp = -1f,
            depthEffect = false,
            chromaticAberration = false,
            saturation = if (dark) 2.2f else 1.8f,
            brightnessMultiplier = if (dark) 1.04f else 1.02f,
            highlightColor = if (dark) 0x66FFFFFF.toInt() else 0x80FFFFFF.toInt(),
        )
    }
}

/** Handle returned by [GlassViewEffect.attachToView] for updating styles or detaching cleanly. */
interface GlassViewEffectHandle {
    fun update(style: GlassViewStyle, cornerRadiiPx: FloatArray? = null)
    fun detach()
}

/**
 * Pure Android [View] / [RenderEffect] entry point reusing the library's production AGSL shaders.
 * Requires Android 13 (API 33+) and does not depend on Jetpack Compose runtime.
 */
object GlassViewEffect {

    internal fun resolveCornerRadiiPx(
        widthPx: Float,
        heightPx: Float,
        density: Float,
        cornerRadiusDp: Float,
        explicitRadiiPx: FloatArray? = null,
    ): FloatArray {
        val maxRadius = min(widthPx, heightPx) * 0.5f
        if (explicitRadiiPx != null && explicitRadiiPx.size == 4) {
            return FloatArray(4) { i -> explicitRadiiPx[i].coerceIn(0f, maxRadius) }
        }
        val radius = if (cornerRadiusDp < 0f) maxRadius else (cornerRadiusDp * density).coerceIn(0f, maxRadius)
        return floatArrayOf(radius, radius, radius, radius)
    }

    internal fun buildColorMatrixValues(
        saturation: Float,
        brightnessMultiplier: Float,
    ): FloatArray? {
        val hasSat = kotlin.math.abs(saturation - 1f) > 0.001f
        val hasBright = kotlin.math.abs(brightnessMultiplier - 1f) > 0.001f
        if (!hasSat && !hasBright) return null
        val matrix = ColorMatrix()
        if (hasSat) matrix.setSaturation(saturation.coerceAtLeast(0f))
        if (hasBright) {
            val scale = brightnessMultiplier.coerceIn(0.1f, 3f)
            val brightMatrix = ColorMatrix(
                floatArrayOf(
                    scale, 0f, 0f, 0f, 0f,
                    0f, scale, 0f, 0f, 0f,
                    0f, 0f, scale, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            matrix.postConcat(brightMatrix)
        }
        return matrix.array
    }

    /**
     * Build a chained [RenderEffect] (Blur -> RoundedRect Refraction -> Vibrancy/Brightness)
     * suitable for `view.setRenderEffect(...)` or `renderNode.setRenderEffect(...)`.
     */
    @RequiresApi(33)
    fun createRenderEffect(
        widthPx: Float,
        heightPx: Float,
        density: Float,
        style: GlassViewStyle = GlassViewStyle.ios27(),
        cornerRadiiPx: FloatArray? = null,
    ): RenderEffect? {
        if (widthPx <= 0f || heightPx <= 0f || density <= 0f) return null
        val radii = resolveCornerRadiiPx(widthPx, heightPx, density, style.cornerRadiusDp, cornerRadiiPx)
        var effect: RenderEffect? = null

        val blurPx = style.blurRadiusDp * density
        if (blurPx > 0.01f) {
            effect = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
        }

        val heightPxRefract = (style.refractionHeightDp * density).coerceAtMost(min(widthPx, heightPx) * 0.5f)
        val amountPx = style.refractionAmountDp * density
        if (heightPxRefract > 0.01f && kotlin.math.abs(amountPx) > 0.01f) {
            val shaderSource = if (style.chromaticAberration) {
                RoundedRectRefractionWithDispersionShaderString
            } else {
                RoundedRectRefractionShaderString
            }
            val shader = RuntimeShader(shaderSource).apply {
                setFloatUniform("size", widthPx, heightPx)
                setFloatUniform("offset", 0f, 0f)
                setFloatUniform("cornerRadii", radii)
                setFloatUniform("refractionHeight", heightPxRefract)
                setFloatUniform("refractionAmount", -amountPx)
                setFloatUniform("depthEffect", if (style.depthEffect) 1f else 0f)
                if (style.chromaticAberration) {
                    setFloatUniform("chromaticAberration", 1f)
                }
            }
            val lensEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
            effect = if (effect != null) RenderEffect.createChainEffect(lensEffect, effect) else lensEffect
        }

        val matrixValues = buildColorMatrixValues(style.saturation, style.brightnessMultiplier)
        if (matrixValues != null) {
            val filter = ColorMatrixColorFilter(matrixValues)
            val colorEffect = RenderEffect.createColorFilterEffect(filter)
            effect = if (effect != null) RenderEffect.createChainEffect(colorEffect, effect) else colorEffect
        }
        return effect
    }

    /**
     * Build the specular rim highlight [RuntimeShader] matching [GlassViewStyle] for drawing
     * onto a native `Canvas` / `Drawable` / `ViewOverlay` (`paint.shader = ...`).
     */
    @RequiresApi(33)
    fun createHighlightShader(
        widthPx: Float,
        heightPx: Float,
        density: Float,
        style: GlassViewStyle = GlassViewStyle.ios27(),
        cornerRadiiPx: FloatArray? = null,
    ): RuntimeShader? {
        if (widthPx <= 0f || heightPx <= 0f || density <= 0f) return null
        val radii = resolveCornerRadiiPx(widthPx, heightPx, density, style.cornerRadiusDp, cornerRadiiPx)
        val opaqueColor = Color.argb(255, Color.red(style.highlightColor), Color.green(style.highlightColor), Color.blue(style.highlightColor))
        return RuntimeShader(DefaultHighlightShaderString).apply {
            setFloatUniform("size", widthPx, heightPx)
            setFloatUniform("cornerRadii", radii)
            setColorUniform("color", opaqueColor)
            setFloatUniform("angle", style.highlightAngleDeg * (PI / 180f).toFloat())
            setFloatUniform("falloff", style.highlightFalloff.coerceAtLeast(0.01f))
        }
    }

    /** Apply the glass [RenderEffect] once using [view]'s current measured dimensions. */
    @RequiresApi(33)
    fun applyToView(
        view: View,
        style: GlassViewStyle = GlassViewStyle.ios27(),
        cornerRadiiPx: FloatArray? = null,
    ): Boolean {
        val w = view.width.toFloat()
        val h = view.height.toFloat()
        if (w <= 0f || h <= 0f) return false
        val density = view.resources.displayMetrics.density
        view.setRenderEffect(createRenderEffect(w, h, density, style, cornerRadiiPx))
        return true
    }

    /**
     * Attach the glass [RenderEffect] to [view] and automatically refresh it whenever [view] resizes.
     * Call [GlassViewEffectHandle.detach] to remove the listener and clear the effect.
     */
    @RequiresApi(33)
    fun attachToView(
        view: View,
        style: GlassViewStyle = GlassViewStyle.ios27(),
        cornerRadiiPx: FloatArray? = null,
    ): GlassViewEffectHandle {
        var currentStyle = style
        var currentRadii = cornerRadiiPx?.copyOf()
        var detached = false
        val listener = View.OnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            if (!detached) applyToView(v, currentStyle, currentRadii)
        }
        view.addOnLayoutChangeListener(listener)
        applyToView(view, currentStyle, currentRadii)
        return object : GlassViewEffectHandle {
            override fun update(style: GlassViewStyle, cornerRadiiPx: FloatArray?) {
                if (detached) return
                currentStyle = style
                currentRadii = cornerRadiiPx?.copyOf()
                applyToView(view, currentStyle, currentRadii)
            }

            override fun detach() {
                if (detached) return
                detached = true
                view.removeOnLayoutChangeListener(listener)
                view.setRenderEffect(null)
            }
        }
    }
}
