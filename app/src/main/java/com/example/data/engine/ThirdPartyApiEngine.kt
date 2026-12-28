package com.example.data.engine

import android.content.Context
import android.util.Base64
import com.example.data.model.AiModelSpec
import com.example.data.model.AspectOption
import com.example.data.model.EngineRoute
import com.example.data.model.MediaMode
import com.example.data.model.ProviderId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.util.concurrent.TimeUnit

data class ExternalGenerationResult(
    val localImageFile: File? = null,
    val remoteVideoUrl: String = ""
)

/**
 * Real HTTPS REST adapters for third-party image/video providers using user-supplied API keys.
 * Authorization headers are never logged. Custom URLs are strictly validated to HTTPS.
 */
class ThirdPartyApiEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generate(
        context: Context,
        model: AiModelSpec,
        prompt: String,
        negativePrompt: String,
        aspect: AspectOption,
        apiKey: String,
        falApiKey: String,
        customBaseUrl: String
    ): ExternalGenerationResult = withContext(Dispatchers.IO) {
        when (model.route) {
            EngineRoute.OPENAI_REST -> {
                val base = if (model.providerId == ProviderId.XAI) {
                    "https://api.x.ai/v1/images/generations"
                } else {
                    "https://api.openai.com/v1/images/generations"
                }
                callOpenAiCompatible(context, base, model.id, prompt, aspect, apiKey)
            }

            EngineRoute.STABILITY_REST -> {
                callStabilityV2(context, model.id, prompt, negativePrompt, aspect, apiKey)
            }

            EngineRoute.BFL_REST -> {
                if (apiKey.isNotBlank()) {
                    callBflFlux(context, model.id, prompt, aspect, apiKey)
                } else if (falApiKey.isNotBlank() && !model.falFallbackId.isNullOrBlank()) {
                    callFalGateway(context, model.falFallbackId, prompt, model.mode, falApiKey)
                } else {
                    throw IllegalStateException("Add a Black Forest Labs or Fal.ai API key in the API Keys tab.")
                }
            }

            EngineRoute.IDEOGRAM_REST -> {
                if (apiKey.isNotBlank()) {
                    callIdeogram(context, model.id, prompt, aspect, apiKey)
                } else if (falApiKey.isNotBlank() && !model.falFallbackId.isNullOrBlank()) {
                    callFalGateway(context, model.falFallbackId, prompt, model.mode, falApiKey)
                } else {
                    throw IllegalStateException("Add an Ideogram or Fal.ai API key in the API Keys tab.")
                }
            }

            EngineRoute.FAL_GATEWAY -> {
                val activeKey = if (falApiKey.isNotBlank()) falApiKey else apiKey
                val endpointModel = model.falFallbackId ?: model.id
                if (activeKey.isBlank()) {
                    throw IllegalStateException("Add a Fal.ai API key (or ${model.company} key) in API Keys.")
                }
                callFalGateway(context, endpointModel, prompt, model.mode, activeKey)
            }

            EngineRoute.CUSTOM_ENDPOINT -> {
                val validatedUrl = validateHttpsUrl(customBaseUrl)
                val endpoint = if (validatedUrl.endsWith("/")) {
                    "${validatedUrl}v1/images/generations"
                } else if (validatedUrl.endsWith("/images/generations")) {
                    validatedUrl
                } else {
                    "$validatedUrl/v1/images/generations"
                }
                callOpenAiCompatible(context, endpoint, model.id, prompt, aspect, apiKey)
            }

            EngineRoute.REPLICATE_GATEWAY -> {
                throw IllegalStateException("Configure your Replicate endpoint under Custom API or use Fal.ai Gateway.")
            }

            EngineRoute.FIREBASE_AI_LOGIC, EngineRoute.OFFLINE_ON_DEVICE -> {
                throw IllegalArgumentException("Route ${model.route} is handled by dedicated engine.")
            }
        }
    }

    private fun callOpenAiCompatible(
        context: Context,
        endpointUrl: String,
        modelId: String,
        prompt: String,
        aspect: AspectOption,
        apiKey: String
    ): ExternalGenerationResult {
        val payload = JSONObject().apply {
            put("model", modelId)
            put("prompt", prompt)
            put("n", 1)
            put("size", aspect.openAiSize)
        }
        val reqBuilder = Request.Builder()
            .url(endpointUrl)
            .post(payload.toString().toRequestBody(jsonMediaType))
        if (apiKey.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer $apiKey")
        }

        client.newCall(reqBuilder.build()).execute().use { res ->
            val bodyStr = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException(parseApiError(res.code, bodyStr))
            }
            val json = JSONObject(bodyStr)
            val dataArr = json.optJSONArray("data") ?: JSONArray()
            val first = dataArr.optJSONObject(0)
                ?: throw IllegalStateException("Provider returned no image data.")
            val b64 = first.optString("b64_json", "")
            if (b64.isNotBlank()) {
                return ExternalGenerationResult(localImageFile = saveBase64Png(context, b64))
            }
            val url = first.optString("url", "")
            if (url.isNotBlank()) {
                return ExternalGenerationResult(localImageFile = downloadToFile(context, url))
            }
            throw IllegalStateException("Response contained neither image URL nor base64 payload.")
        }
    }

    private fun callStabilityV2(
        context: Context,
        modelId: String,
        prompt: String,
        negativePrompt: String,
        aspect: AspectOption,
        apiKey: String
    ): ExternalGenerationResult {
        val url = if (modelId == "stable-image-ultra") {
            "https://api.stability.ai/v2beta/stable-image/generate/ultra"
        } else {
            "https://api.stability.ai/v2beta/stable-image/generate/sd3"
        }
        val formBuilder = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("prompt", prompt)
            .addFormDataPart("output_format", "png")
            .addFormDataPart("aspect_ratio", aspect.label)
        if (modelId != "stable-image-ultra") {
            formBuilder.addFormDataPart("model", modelId)
        }
        if (negativePrompt.isNotBlank()) {
            formBuilder.addFormDataPart("negative_prompt", negativePrompt)
        }

        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $apiKey")
            .header("Accept", "image/*")
            .post(formBuilder.build())
            .build()

        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                throw IllegalStateException(parseApiError(res.code, res.body?.string().orEmpty()))
            }
            val bytes = res.body?.bytes() ?: throw IllegalStateException("Empty image stream from Stability AI.")
            return ExternalGenerationResult(localImageFile = saveBytesPng(context, bytes))
        }
    }

    private suspend fun callBflFlux(
        context: Context,
        modelId: String,
        prompt: String,
        aspect: AspectOption,
        apiKey: String
    ): ExternalGenerationResult {
        val payload = JSONObject().apply {
            put("prompt", prompt)
            put("aspect_ratio", aspect.label)
        }
        val req = Request.Builder()
            .url("https://api.bfl.ai/v1/$modelId")
            .header("x-key", apiKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        val pollingUrl = client.newCall(req).execute().use { res ->
            val bodyStr = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseApiError(res.code, bodyStr))
            val json = JSONObject(bodyStr)
            json.optString("polling_url").ifBlank {
                "https://api.bfl.ai/v1/get_result?id=${json.getString("id")}"
            }
        }

        repeat(24) {
            delay(2000L)
            val pollReq = Request.Builder()
                .url(pollingUrl)
                .header("x-key", apiKey)
                .get()
                .build()
            client.newCall(pollReq).execute().use { pollRes ->
                val pollBody = pollRes.body?.string().orEmpty()
                if (!pollRes.isSuccessful) throw IllegalStateException(parseApiError(pollRes.code, pollBody))
                val json = JSONObject(pollBody)
                when (json.optString("status")) {
                    "Ready" -> {
                        val sampleUrl = json.optJSONObject("result")?.optString("sample").orEmpty()
                        if (sampleUrl.isNotBlank()) {
                            return ExternalGenerationResult(localImageFile = downloadToFile(context, sampleUrl))
                        }
                        throw IllegalStateException("FLUX completed without an output image URL.")
                    }
                    "Error", "Failed" -> throw IllegalStateException("FLUX generation failed on server.")
                }
            }
        }
        throw IllegalStateException("FLUX generation timed out while waiting for result.")
    }

    private fun callIdeogram(
        context: Context,
        modelId: String,
        prompt: String,
        aspect: AspectOption,
        apiKey: String
    ): ExternalGenerationResult {
        val ratio = when (aspect) {
            AspectOption.SQUARE -> "ASPECT_1_1"
            AspectOption.LANDSCAPE -> "ASPECT_16_9"
            AspectOption.PORTRAIT -> "ASPECT_9_16"
            AspectOption.CINEMA -> "ASPECT_4_3"
            AspectOption.EDITORIAL -> "ASPECT_3_4"
        }
        val payload = JSONObject().apply {
            put("image_request", JSONObject().apply {
                put("prompt", prompt)
                put("aspect_ratio", ratio)
                put("model", modelId)
                put("magic_prompt_option", "AUTO")
            })
        }
        val req = Request.Builder()
            .url("https://api.ideogram.ai/generate")
            .header("Api-Key", apiKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(req).execute().use { res ->
            val bodyStr = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseApiError(res.code, bodyStr))
            val url = JSONObject(bodyStr).optJSONArray("data")?.optJSONObject(0)?.optString("url").orEmpty()
            if (url.isBlank()) throw IllegalStateException("Ideogram returned no image URL.")
            return ExternalGenerationResult(localImageFile = downloadToFile(context, url))
        }
    }

    private fun callFalGateway(
        context: Context,
        falModelPath: String,
        prompt: String,
        mode: MediaMode,
        falKey: String
    ): ExternalGenerationResult {
        val safePath = falModelPath.trimStart('/')
        val payload = JSONObject().apply {
            put("prompt", prompt)
        }
        val req = Request.Builder()
            .url("https://fal.run/$safePath")
            .header("Authorization", "Key $falKey")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(req).execute().use { res ->
            val bodyStr = res.body?.string().orEmpty()
            if (!res.isSuccessful) throw IllegalStateException(parseApiError(res.code, bodyStr))
            val json = JSONObject(bodyStr)
            if (mode == MediaMode.VIDEO) {
                val videoUrl = json.optJSONObject("video")?.optString("url").orEmpty()
                    .ifBlank { json.optString("video_url") }
                if (videoUrl.isBlank()) throw IllegalStateException("Video job accepted; open Fal.ai dashboard or retry.")
                return ExternalGenerationResult(remoteVideoUrl = videoUrl)
            }
            val imgUrl = json.optJSONArray("images")?.optJSONObject(0)?.optString("url").orEmpty()
                .ifBlank { json.optJSONObject("image")?.optString("url").orEmpty() }
            if (imgUrl.isBlank()) throw IllegalStateException("Fal.ai returned no image URL.")
            return ExternalGenerationResult(localImageFile = downloadToFile(context, imgUrl))
        }
    }

    private fun validateHttpsUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) {
            throw IllegalStateException("Please enter your HTTPS endpoint URL in the API Keys tab.")
        }
        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            throw IllegalStateException("Invalid endpoint URL format.")
        }
        if (uri.scheme?.lowercase() != "https" || uri.host.isNullOrBlank()) {
            throw IllegalStateException("Only secure https:// endpoints are allowed.")
        }
        return trimmed
    }

    private fun downloadToFile(context: Context, url: String): File {
        val uri = URI(url)
        if (uri.scheme?.lowercase() != "https") {
            throw IllegalStateException("Blocked insecure media download URL.")
        }
        val req = Request.Builder().url(url).get().build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) throw IllegalStateException("Failed downloading result (${res.code}).")
            val bytes = res.body?.bytes() ?: throw IllegalStateException("Empty download body.")
            return saveBytesPng(context, bytes)
        }
    }

    private fun saveBase64Png(context: Context, base64: String): File =
        saveBytesPng(context, Base64.decode(base64, Base64.DEFAULT))

    private fun saveBytesPng(context: Context, bytes: ByteArray): File {
        val dir = File(context.filesDir, "creations").apply { mkdirs() }
        val file = File(dir, "kala_api_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }

    private fun parseApiError(code: Int, body: String): String {
        val detail = try {
            val json = JSONObject(body)
            json.optJSONObject("error")?.optString("message")
                ?.ifBlank { json.optString("message") }
                ?: json.optString("detail")
        } catch (_: Exception) {
            body.take(180)
        }.orEmpty()
        return if (detail.isNotBlank()) "HTTP $code: $detail" else "Provider request failed (HTTP $code)."
    }
}
