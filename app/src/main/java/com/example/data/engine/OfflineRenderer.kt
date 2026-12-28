package com.example.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.model.AspectOption
import com.example.data.model.StylePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 100% On-Device Offline Studio Renderer.
 * Produces atmospheric high-resolution poster art & motion-reel keyframes locally
 * with zero internet requirement, driven deterministically by prompt keywords,
 * style preset, and aspect ratio.
 */
object OfflineRenderer {

    private data class Palette(
        val skyTop: Int,
        val skyMid: Int,
        val skyBottom: Int,
        val glowPrimary: Int,
        val glowSecondary: Int,
        val silhouetteDark: Int,
        val accentLine: Int
    )

    suspend fun renderToLocalFile(
        context: Context,
        prompt: String,
        modelId: String,
        style: StylePreset,
        aspect: AspectOption,
        isVideoKeyframe: Boolean
    ): File = withContext(Dispatchers.Default) {
        val width = aspect.widthPx
        val height = aspect.heightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val seed = abs(prompt.lowercase().hashCode().toLong() + modelId.hashCode() * 31L + style.ordinal * 997L)
        val rng = Random(seed)
        val palette = pickPalette(prompt, style)

        if (modelId == "kala-offline-editorial") {
            drawEditorialPoster(canvas, width, height, prompt, style, palette, rng)
        } else {
            drawAtmosphericArt(canvas, width, height, prompt, style, palette, rng, isVideoKeyframe)
        }

        val dir = File(context.filesDir, "creations").apply { mkdirs() }
        val file = File(dir, "kala_offline_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()
        file
    }

    private fun pickPalette(prompt: String, style: StylePreset): Palette {
        val lower = prompt.lowercase()
        return when {
            style == StylePreset.CYBERPUNK || anyMatch(lower, "neon", "cyber", "tokyo", "night city", "sci-fi", "laser") ->
                Palette(
                    skyTop = Color.parseColor("#060918"),
                    skyMid = Color.parseColor("#112142"),
                    skyBottom = Color.parseColor("#1F1035"),
                    glowPrimary = Color.parseColor("#22D3EE"),
                    glowSecondary = Color.parseColor("#FB7185"),
                    silhouetteDark = Color.parseColor("#070B14"),
                    accentLine = Color.parseColor("#67E8F9")
                )
            style == StylePreset.HERITAGE || anyMatch(lower, "temple", "sunset", "sunrise", "gold", "desert", "royal", "india", "fire", "सूर्य", "मंदिर") ->
                Palette(
                    skyTop = Color.parseColor("#1B1020"),
                    skyMid = Color.parseColor("#7C2D12"),
                    skyBottom = Color.parseColor("#F59E0B"),
                    glowPrimary = Color.parseColor("#FDE68A"),
                    glowSecondary = Color.parseColor("#FB923C"),
                    silhouetteDark = Color.parseColor("#140B0E"),
                    accentLine = Color.parseColor("#FBBF24")
                )
            anyMatch(lower, "ocean", "water", "sea", "wave", "lake", "rain", "ice", "snow", "समुद्र", "पानी", "बारिश") ->
                Palette(
                    skyTop = Color.parseColor("#040B1A"),
                    skyMid = Color.parseColor("#0C3554"),
                    skyBottom = Color.parseColor("#0E7490"),
                    glowPrimary = Color.parseColor("#38BDF8"),
                    glowSecondary = Color.parseColor("#2DD4BF"),
                    silhouetteDark = Color.parseColor("#04101C"),
                    accentLine = Color.parseColor("#7DD3FC")
                )
            anyMatch(lower, "forest", "nature", "jungle", "green", "tree", "garden", "meadow", "जंगल", "प्रकृति", "पहाड़") ->
                Palette(
                    skyTop = Color.parseColor("#071614"),
                    skyMid = Color.parseColor("#134E4A"),
                    skyBottom = Color.parseColor("#3F6212"),
                    glowPrimary = Color.parseColor("#A3E635"),
                    glowSecondary = Color.parseColor("#34D399"),
                    silhouetteDark = Color.parseColor("#06120F"),
                    accentLine = Color.parseColor("#86EFAC")
                )
            style == StylePreset.ANIME || anyMatch(lower, "galaxy", "space", "star", "dream", "magic", "aurora", "अंतरिक्ष", "तारे") ->
                Palette(
                    skyTop = Color.parseColor("#0D0824"),
                    skyMid = Color.parseColor("#3B1D6A"),
                    skyBottom = Color.parseColor("#0F3B5C"),
                    glowPrimary = Color.parseColor("#C084FC"),
                    glowSecondary = Color.parseColor("#38BDF8"),
                    silhouetteDark = Color.parseColor("#090617"),
                    accentLine = Color.parseColor("#E879F9")
                )
            else ->
                Palette(
                    skyTop = Color.parseColor("#0C111E"),
                    skyMid = Color.parseColor("#1E2942"),
                    skyBottom = Color.parseColor("#5C3316"),
                    glowPrimary = Color.parseColor("#F5A623"),
                    glowSecondary = Color.parseColor("#22D3EE"),
                    silhouetteDark = Color.parseColor("#080B12"),
                    accentLine = Color.parseColor("#FCD34D")
                )
        }
    }

    private fun anyMatch(text: String, vararg keys: String): Boolean = keys.any { it in text }

    private fun drawAtmosphericArt(
        canvas: Canvas,
        w: Int,
        h: Int,
        prompt: String,
        style: StylePreset,
        palette: Palette,
        rng: Random,
        isVideoKeyframe: Boolean
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Multi-stop cinematic sky gradient
        paint.shader = LinearGradient(
            0f, 0f, w * 0.2f, h.toFloat(),
            intArrayOf(palette.skyTop, palette.skyMid, palette.skyBottom),
            floatArrayOf(0f, 0.56f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)

        // 2. Luminous radial celestial / key light
        val sunX = w * (0.28f + rng.nextFloat() * 0.44f)
        val sunY = h * (0.28f + rng.nextFloat() * 0.28f)
        val sunRadius = minOf(w, h) * (0.38f + rng.nextFloat() * 0.14f)
        paint.shader = RadialGradient(
            sunX, sunY, sunRadius,
            intArrayOf(withAlpha(palette.glowPrimary, 210), withAlpha(palette.glowSecondary, 90), Color.TRANSPARENT),
            floatArrayOf(0f, 0.42f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(sunX, sunY, sunRadius, paint)

        // 3. Crisp celestial disc or geometric halo
        paint.shader = null
        paint.color = withAlpha(palette.glowPrimary, 235)
        val discR = minOf(w, h) * 0.095f
        canvas.drawCircle(sunX, sunY, discR, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = withAlpha(palette.accentLine, 120)
        canvas.drawCircle(sunX, sunY, discR * 1.48f, paint)
        paint.style = Paint.Style.FILL

        // 4. Secondary atmospheric wash
        val secX = if (sunX > w * 0.5f) w * 0.2f else w * 0.8f
        val secY = h * 0.65f
        val secR = minOf(w, h) * 0.45f
        paint.shader = RadialGradient(
            secX, secY, secR,
            intArrayOf(withAlpha(palette.glowSecondary, 115), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(secX, secY, secR, paint)
        paint.shader = null

        // 5. Starfield / atmospheric dust motes
        repeat(90) {
            val px = rng.nextFloat() * w
            val py = rng.nextFloat() * h * 0.72f
            val r = 1.2f + rng.nextFloat() * 2.8f
            paint.color = withAlpha(Color.WHITE, 60 + rng.nextInt(155))
            canvas.drawCircle(px, py, r, paint)
        }

        // 6. Layered depth ridges / silhouettes
        val layers = if (style == StylePreset.MINIMAL) 2 else 4
        for (layer in 0 until layers) {
            val baseY = h * (0.56f + layer * 0.09f)
            val amplitude = h * (0.11f - layer * 0.018f)
            val alpha = 115 + layer * 35
            val path = Path().apply {
                moveTo(0f, h.toFloat())
                lineTo(0f, baseY)
                val steps = 14
                for (i in 1..steps) {
                    val x = (w.toFloat() / steps) * i
                    val wave = sin(i * 0.85 + layer * 1.7 + rng.nextDouble() * 0.4).toFloat()
                    val peak = cos(i * 1.6 + layer).toFloat() * 0.4f
                    val y = baseY - abs(wave + peak) * amplitude
                    lineTo(x, y)
                }
                lineTo(w.toFloat(), h.toFloat())
                close()
            }
            paint.color = blendColor(palette.skyMid, palette.silhouetteDark, 0.35f + layer * 0.21f)
                .let { withAlpha(it, alpha.coerceAtMost(255)) }
            canvas.drawPath(path, paint)
        }

        // 7. Horizon light sheen reflection bands
        for (i in 0 until 12) {
            val y = h * 0.76f + i * (h * 0.019f)
            val halfW = (w * (0.28f - i * 0.018f)).coerceAtLeast(w * 0.04f)
            paint.color = withAlpha(palette.glowPrimary, (110 - i * 8).coerceAtLeast(18))
            canvas.drawRoundRect(
                RectF(sunX - halfW, y, sunX + halfW, y + 4f),
                2f, 2f, paint
            )
        }

        // 8. Bokeh floating orbs
        repeat(16) {
            val bx = rng.nextFloat() * w
            val by = rng.nextFloat() * h
            val br = minOf(w, h) * (0.02f + rng.nextFloat() * 0.055f)
            paint.color = withAlpha(
                if (it % 2 == 0) palette.glowPrimary else palette.glowSecondary,
                16 + rng.nextInt(32)
            )
            canvas.drawCircle(bx, by, br, paint)
        }

        // 9. Subtle bottom vignette + prompt caption strip
        paint.shader = LinearGradient(
            0f, h * 0.68f, 0f, h.toFloat(),
            intArrayOf(Color.TRANSPARENT, withAlpha(Color.BLACK, 195)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.68f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        drawCornerBadge(
            canvas, w, h,
            badgeText = if (isVideoKeyframe) "OFFLINE MOTION KEYFRAME" else "KALA OFFLINE RENDER",
            prompt = prompt,
            accent = palette.accentLine
        )
    }

    private fun drawEditorialPoster(
        canvas: Canvas,
        w: Int,
        h: Int,
        prompt: String,
        style: StylePreset,
        palette: Palette,
        rng: Random
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(palette.skyTop, palette.silhouetteDark),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Architectural grid lines
        paint.color = withAlpha(palette.accentLine, 26)
        paint.strokeWidth = 2f
        val step = (minOf(w, h) / 8f)
        var gx = step
        while (gx < w) {
            canvas.drawLine(gx, 0f, gx, h.toFloat(), paint)
            gx += step
        }
        var gy = step
        while (gy < h) {
            canvas.drawLine(0f, gy, w.toFloat(), gy, paint)
            gy += step
        }

        // Bold geometric centerpiece
        val cx = w * 0.5f
        val cy = h * 0.44f
        val radius = minOf(w, h) * 0.25f
        paint.shader = RadialGradient(
            cx - radius * 0.25f, cy - radius * 0.25f, radius * 1.4f,
            intArrayOf(palette.glowPrimary, palette.glowSecondary, withAlpha(palette.skyMid, 200)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius, paint)
        paint.shader = null

        // Tilted accent frame
        canvas.save()
        canvas.rotate(-12f + rng.nextFloat() * 24f, cx, cy)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.color = withAlpha(Color.WHITE, 190)
        canvas.drawRect(cx - radius * 0.78f, cy - radius * 0.78f, cx + radius * 0.78f, cy + radius * 0.78f, paint)
        canvas.restore()
        paint.style = Paint.Style.FILL

        // Poster border
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = withAlpha(palette.accentLine, 120)
        val pad = minOf(w, h) * 0.055f
        canvas.drawRoundRect(RectF(pad, pad, w - pad, h - pad), 20f, 20f, paint)
        paint.style = Paint.Style.FILL

        drawCornerBadge(
            canvas, w, h,
            badgeText = "EDITORIAL • ${style.labelEn.uppercase()}",
            prompt = prompt,
            accent = palette.accentLine
        )
    }

    private fun drawCornerBadge(
        canvas: Canvas,
        w: Int,
        h: Int,
        badgeText: String,
        prompt: String,
        accent: Int
    ) {
        val margin = minOf(w, h) * 0.06f
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = minOf(w, h) * 0.024f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        canvas.drawText(badgeText, margin, margin + labelPaint.textSize, labelPaint)

        val snippet = prompt.trim().take(72).let { if (prompt.trim().length > 72) "$it…" else it }
        if (snippet.isNotEmpty()) {
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 232)
                textSize = minOf(w, h) * 0.036f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val lines = wrapText(snippet, titlePaint, w - margin * 2f).take(2)
            var y = h - margin - (lines.size - 1) * (titlePaint.textSize * 1.28f)
            for (line in lines) {
                canvas.drawText(line, margin, y, titlePaint)
                y += titlePaint.textSize * 1.28f
            }
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    private fun blendColor(c1: Int, c2: Int, ratio: Float): Int {
        val r = ratio.coerceIn(0f, 1f)
        val inv = 1f - r
        return Color.rgb(
            (Color.red(c1) * inv + Color.red(c2) * r).toInt(),
            (Color.green(c1) * inv + Color.green(c2) * r).toInt(),
            (Color.blue(c1) * inv + Color.blue(c2) * r).toInt()
        )
    }
}
