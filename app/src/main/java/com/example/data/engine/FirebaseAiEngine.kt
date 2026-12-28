package com.example.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AspectOption
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream

private const val TAG = "FirebaseAiEngine"
private const val IMAGE_TIMEOUT_MS = 60_000L
private const val PRIMARY_TEXT_TIMEOUT_MS = 25_000L
private const val FALLBACK_TEXT_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

/**
 * Built-in Google AI Engine powered by Firebase AI Logic (no client API key required).
 * - Image Generation: gemini-nano-banana-2.1, gemini-3-pro-image, gemini-3.1-flash-lite-image
 * - Prompt Enhancer: gemini-4-hydrogen (LOW) with automatic failover to gemini-3.5-flash-lite (MINIMAL)
 */
class FirebaseAiEngine {

    private val primaryTextModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackTextModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    suspend fun enhancePrompt(
        rawPrompt: String,
        isVideo: Boolean,
        styleHint: String
    ): String {
        val medium = if (isVideo) "cinematic AI video" else "high-detail AI photograph"
        val instruction = buildString {
            append("Rewrite this short user prompt into one vivid, rich, camera-ready prompt for a $medium. ")
            append("Describe subject, lighting, lens/camera motion, atmosphere, and color palette. ")
            if (styleHint.isNotBlank()) append("Keep this style influence: $styleHint. ")
            append("Reply with ONLY the improved prompt text in 1-2 crisp sentences, no quotes or preamble.\n\n")
            append("User prompt: $rawPrompt")
        }

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(instruction).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            val result = buffer.toString().trim()
            if (result.isBlank()) {
                throw IllegalStateException("Prompt enhancer returned an empty response.")
            }
            result
        }
    }

    suspend fun generateImageToFile(
        context: Context,
        modelId: String,
        prompt: String,
        aspect: AspectOption,
        resolutionLabel: String
    ): File {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(mapAspectRatio(aspect))
                .setImageSize(mapImageSize(resolutionLabel))
                .build()
        }

        val model = Firebase.ai.generativeModel(
            modelName = modelId,
            generationConfig = config
        )

        val bitmap: Bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
            val response = model.generateContent(prompt)
            val imagePart = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
            imagePart?.image
                ?: throw IllegalStateException("Model returned no image data. Check prompt safety or billing tier.")
        }

        return withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "creations").apply { mkdirs() }
            val file = File(dir, "kala_gemini_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            file
        }
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TEXT_TIMEOUT_MS) { block(primaryTextModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary text model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary text model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TEXT_TIMEOUT_MS) { block(fallbackTextModel) }
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private fun mapAspectRatio(option: AspectOption): AspectRatio = when (option) {
        AspectOption.SQUARE -> AspectRatio.SQUARE_1x1
        AspectOption.LANDSCAPE -> AspectRatio.LANDSCAPE_16x9
        AspectOption.PORTRAIT -> AspectRatio.PORTRAIT_9x16
        AspectOption.CINEMA -> AspectRatio.LANDSCAPE_4x3
        AspectOption.EDITORIAL -> AspectRatio.PORTRAIT_3x4
    }

    private fun mapImageSize(res: String): ImageSize = when (res) {
        "2K" -> ImageSize.SIZE_2K
        "4K" -> ImageSize.SIZE_4K
        else -> ImageSize.SIZE_1K
    }
}
