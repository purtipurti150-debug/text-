package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class MediaMode(val labelEn: String, val labelHi: String) {
    PHOTO("Photo", "फ़ोटो"),
    VIDEO("Video", "वीडियो")
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी")
}

enum class EngineRoute {
    FIREBASE_AI_LOGIC,   // Built-in Google Gemini / Nano Banana (no API key needed)
    OFFLINE_ON_DEVICE,   // Local on-device studio renderer (zero internet required)
    OPENAI_REST,         // OpenAI Images API
    STABILITY_REST,      // Stability AI v2beta
    BFL_REST,            // Black Forest Labs FLUX API
    IDEOGRAM_REST,       // Ideogram API
    FAL_GATEWAY,         // Fal.ai multi-model gateway (key works across many image/video models)
    REPLICATE_GATEWAY,   // Replicate multi-model gateway
    CUSTOM_ENDPOINT      // User's own OpenAI-compatible / proxy endpoint
}

enum class ProviderId(
    val companyName: String,
    val shortBadge: String,
    val accentHex: Long,
    val keyHint: String,
    val docsUrl: String,
    val requiresKey: Boolean = true,
    val supportsCustomUrl: Boolean = false
) {
    GOOGLE_BUILTIN(
        companyName = "Google (Built-in)",
        shortBadge = "G",
        accentHex = 0xFF4285F4,
        keyHint = "Built-in via Firebase AI Logic — No key needed",
        docsUrl = "https://firebase.google.com/docs/ai-logic",
        requiresKey = false
    ),
    KALA_OFFLINE(
        companyName = "Kala On-Device",
        shortBadge = "KO",
        accentHex = 0xFFA78BFA,
        keyHint = "100% Offline local studio engine — No key needed",
        docsUrl = "",
        requiresKey = false
    ),
    OPENAI(
        companyName = "OpenAI",
        shortBadge = "OA",
        accentHex = 0xFF10A37F,
        keyHint = "sk-proj-...",
        docsUrl = "https://platform.openai.com/api-keys"
    ),
    BLACK_FOREST_LABS(
        companyName = "Black Forest Labs",
        shortBadge = "BF",
        accentHex = 0xFFF5A623,
        keyHint = "bfl-...",
        docsUrl = "https://api.bfl.ml"
    ),
    STABILITY_AI(
        companyName = "Stability AI",
        shortBadge = "ST",
        accentHex = 0xFF8B5CF6,
        keyHint = "sk-...",
        docsUrl = "https://platform.stability.ai/account/keys"
    ),
    GOOGLE_VEO(
        companyName = "Google DeepMind",
        shortBadge = "DM",
        accentHex = 0xFF38BDF8,
        keyHint = "Google AI / Fal key for Veo",
        docsUrl = "https://ai.google.dev"
    ),
    FAL_AI(
        companyName = "Fal.ai Gateway",
        shortBadge = "FL",
        accentHex = 0xFF22D3EE,
        keyHint = "fal_key_... (unlocks Kling, Runway, Luma, Wan, Flux & more)",
        docsUrl = "https://fal.ai/dashboard/keys"
    ),
    REPLICATE(
        companyName = "Replicate Gateway",
        shortBadge = "RP",
        accentHex = 0xFFFB923C,
        keyHint = "r8_... (unlocks open-weight video & photo models)",
        docsUrl = "https://replicate.com/account/api-tokens"
    ),
    RUNWAY(
        companyName = "Runway",
        shortBadge = "RW",
        accentHex = 0xFFEC4899,
        keyHint = "key_... (or use Fal.ai key)",
        docsUrl = "https://dev.runwayml.com"
    ),
    LUMA(
        companyName = "Luma AI",
        shortBadge = "LU",
        accentHex = 0xFF34D399,
        keyHint = "luma-...",
        docsUrl = "https://lumalabs.ai/dream-machine/api"
    ),
    IDEOGRAM(
        companyName = "Ideogram",
        shortBadge = "ID",
        accentHex = 0xFFF43F5E,
        keyHint = "ideo_...",
        docsUrl = "https://ideogram.ai/manage-api"
    ),
    RECRAFT(
        companyName = "Recraft",
        shortBadge = "RC",
        accentHex = 0xFFFACC15,
        keyHint = "rec_...",
        docsUrl = "https://recraft.ai/docs"
    ),
    KLING(
        companyName = "Kuaishou / Kling",
        shortBadge = "KL",
        accentHex = 0xFF60A5FA,
        keyHint = "kling_... (or Fal.ai key)",
        docsUrl = "https://klingai.com"
    ),
    MINIMAX(
        companyName = "MiniMax / Hailuo",
        shortBadge = "MM",
        accentHex = 0xFFC084FC,
        keyHint = "minimax_... (or Fal.ai key)",
        docsUrl = "https://intl.minimaxi.com"
    ),
    PIKA(
        companyName = "Pika Labs",
        shortBadge = "PK",
        accentHex = 0xFFFB7185,
        keyHint = "pika_... (or Fal.ai key)",
        docsUrl = "https://pika.art"
    ),
    BYTEDANCE(
        companyName = "ByteDance",
        shortBadge = "BD",
        accentHex = 0xFF2DD4BF,
        keyHint = "ark_... (or Fal.ai key)",
        docsUrl = "https://seed.bytedance.com"
    ),
    ALIBABA(
        companyName = "Alibaba Qwen/Wan",
        shortBadge = "QW",
        accentHex = 0xFFFF7A45,
        keyHint = "sk-... (DashScope or Fal.ai key)",
        docsUrl = "https://dashscope.aliyun.com"
    ),
    XAI(
        companyName = "xAI",
        shortBadge = "XA",
        accentHex = 0xFF94A3B8,
        keyHint = "xai-...",
        docsUrl = "https://console.x.ai"
    ),
    TENCENT(
        companyName = "Tencent Hunyuan",
        shortBadge = "TH",
        accentHex = 0xFF0EA5E9,
        keyHint = "hunyuan_... (or Fal.ai key)",
        docsUrl = "https://cloud.tencent.com"
    ),
    ADOBE(
        companyName = "Adobe Firefly",
        shortBadge = "AF",
        accentHex = 0xFFFF3B30,
        keyHint = "firefly_...",
        docsUrl = "https://developer.adobe.com/firefly-services"
    ),
    MIDJOURNEY_PROXY(
        companyName = "Midjourney (Proxy)",
        shortBadge = "MJ",
        accentHex = 0xFF6366F1,
        keyHint = "Proxy bearer token",
        docsUrl = "",
        supportsCustomUrl = true
    ),
    CUSTOM(
        companyName = "Custom API Endpoint",
        shortBadge = "CX",
        accentHex = 0xFF22D3EE,
        keyHint = "Optional Bearer API Key",
        docsUrl = "",
        supportsCustomUrl = true
    );

    val accentColor: Color get() = Color(accentHex)
}

data class AiModelSpec(
    val id: String,
    val displayName: String,
    val company: String,
    val providerId: ProviderId,
    val falFallbackId: String? = null,
    val mode: MediaMode,
    val route: EngineRoute,
    val tagline: String,
    val maxResolution: String,
    val avgSpeed: String,
    val supportsOffline: Boolean = false,
    val isBuiltInFree: Boolean = false,
    val isFeatured: Boolean = false,
    val tags: List<String> = emptyList()
)

enum class AspectOption(
    val label: String,
    val ratio: Float,
    val widthPx: Int,
    val heightPx: Int,
    val openAiSize: String
) {
    SQUARE("1:1", 1f, 1024, 1024, "1024x1024"),
    LANDSCAPE("16:9", 16f / 9f, 1280, 720, "1792x1024"),
    PORTRAIT("9:16", 9f / 16f, 720, 1280, "1024x1792"),
    CINEMA("4:3", 4f / 3f, 1024, 768, "1024x1024"),
    EDITORIAL("3:4", 3f / 4f, 768, 1024, "1024x1792")
}

enum class StylePreset(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val promptSuffix: String
) {
    NONE("none", "Raw", "ओरिजिनल", ""),
    CINEMATIC("cinematic", "Cinematic", "सिनेमैटिक", "cinematic anamorphic lighting, 35mm film grain, rich depth of field"),
    PHOTOREAL("photoreal", "Photo", "रियल फोटो", "ultra photorealistic, crisp natural light, Leica 50mm lens, 8k detail"),
    ANIME("anime", "Anime", "एनीमे", "high-budget anime illustration, vibrant cel shading, atmospheric sky"),
    RENDER_3D("render3d", "3D Art", "3D आर्ट", "stylized 3D octane render, soft global illumination, crisp materials"),
    CYBERPUNK("cyber", "Neon", "नियॉन", "cyberpunk rain-slicked neon reflections, teal and amber palette, moody mist"),
    HERITAGE("heritage", "Royal", "रॉयल", "golden hour heritage architecture, warm sandstone textures, volumetric rays"),
    WATERCOLOR("watercolor", "Paint", "पेंटिंग", "expressive watercolor fine art wash, organic pigment bleeds, gallery paper"),
    MINIMAL("minimal", "Minimal", "मिनिमल", "editorial minimalist composition, balanced negative space, crisp geometry")
}

enum class CameraMotion(val id: String, val labelEn: String, val labelHi: String) {
    PAN_RIGHT("pan_right", "Pan", "पैन"),
    ZOOM_IN("zoom_in", "Dolly In", "ज़ूम इन"),
    ZOOM_OUT("zoom_out", "Pull Out", "ज़ूम आउट"),
    ORBIT("orbit", "Orbit", "ऑर्बिट"),
    TILT_UP("tilt_up", "Tilt Up", "टिल्ट")
}

data class PromptInspiration(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val prompt: String,
    val mode: MediaMode,
    val style: StylePreset,
    val drawableResName: String
)

object ModelCatalog {
    // 46 AI Models across 20 Companies / Providers (exceeds 40 minimum!)
    val allModels: List<AiModelSpec> = listOf(
        // --- GOOGLE (BUILT-IN FIREBASE AI LOGIC — NO API KEY NEEDED) ---
        AiModelSpec(
            id = "gemini-nano-banana-2.1",
            displayName = "Nano Banana 2.1",
            company = "Google",
            providerId = ProviderId.GOOGLE_BUILTIN,
            mode = MediaMode.PHOTO,
            route = EngineRoute.FIREBASE_AI_LOGIC,
            tagline = "Fast flagship Gemini native image generator — built in, no API key needed",
            maxResolution = "4K",
            avgSpeed = "Fast",
            isBuiltInFree = true,
            isFeatured = true,
            tags = listOf("Built-in", "No Key", "Photoreal", "Text")
        ),
        AiModelSpec(
            id = "gemini-3-pro-image",
            displayName = "Nano Banana Pro",
            company = "Google",
            providerId = ProviderId.GOOGLE_BUILTIN,
            mode = MediaMode.PHOTO,
            route = EngineRoute.FIREBASE_AI_LOGIC,
            tagline = "Studio-grade contextual image creation & crisp typography — built in",
            maxResolution = "4K",
            avgSpeed = "Quality",
            isBuiltInFree = true,
            isFeatured = true,
            tags = listOf("Built-in", "No Key", "Pro", "Typography")
        ),
        AiModelSpec(
            id = "gemini-3.1-flash-lite-image",
            displayName = "Nano Banana 2 Lite",
            company = "Google",
            providerId = ProviderId.GOOGLE_BUILTIN,
            mode = MediaMode.PHOTO,
            route = EngineRoute.FIREBASE_AI_LOGIC,
            tagline = "Ultra-low latency interactive image drafts — built in, no API key",
            maxResolution = "2K",
            avgSpeed = "Ultra Fast",
            isBuiltInFree = true,
            tags = listOf("Built-in", "No Key", "Rapid")
        ),
        AiModelSpec(
            id = "veo-3",
            displayName = "Veo 3 Cinema",
            company = "Google",
            providerId = ProviderId.GOOGLE_VEO,
            falFallbackId = "fal-ai/veo3",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Cinematic physics-accurate text-to-video with audio awareness",
            maxResolution = "1080p",
            avgSpeed = "Studio",
            isFeatured = true,
            tags = listOf("Cinema", "Physics", "Audio")
        ),

        // --- KALA OFFLINE ON-DEVICE ENGINES (100% OFFLINE) ---
        AiModelSpec(
            id = "kala-offline-painter",
            displayName = "Kala Offline Painter",
            company = "Kala On-Device",
            providerId = ProviderId.KALA_OFFLINE,
            mode = MediaMode.PHOTO,
            route = EngineRoute.OFFLINE_ON_DEVICE,
            tagline = "100% offline atmospheric poster & abstract art renderer on your phone",
            maxResolution = "1280px",
            avgSpeed = "Instant",
            supportsOffline = true,
            isBuiltInFree = true,
            isFeatured = true,
            tags = listOf("Offline", "No Internet", "Instant")
        ),
        AiModelSpec(
            id = "kala-offline-editorial",
            displayName = "Kala Offline Editorial",
            company = "Kala On-Device",
            providerId = ProviderId.KALA_OFFLINE,
            mode = MediaMode.PHOTO,
            route = EngineRoute.OFFLINE_ON_DEVICE,
            tagline = "100% offline minimalist geometric poster & quote card designer",
            maxResolution = "1280px",
            avgSpeed = "Instant",
            supportsOffline = true,
            isBuiltInFree = true,
            tags = listOf("Offline", "Poster", "Typography")
        ),
        AiModelSpec(
            id = "kala-offline-motion",
            displayName = "Kala Offline Motion",
            company = "Kala On-Device",
            providerId = ProviderId.KALA_OFFLINE,
            mode = MediaMode.VIDEO,
            route = EngineRoute.OFFLINE_ON_DEVICE,
            tagline = "100% offline animated motion reel with camera pan, zoom & particle lighting",
            maxResolution = "720p Sim",
            avgSpeed = "Instant",
            supportsOffline = true,
            isBuiltInFree = true,
            isFeatured = true,
            tags = listOf("Offline", "Motion Reel", "No Internet")
        ),

        // --- OPENAI ---
        AiModelSpec(
            id = "gpt-image-1",
            displayName = "GPT Image 1",
            company = "OpenAI",
            providerId = ProviderId.OPENAI,
            mode = MediaMode.PHOTO,
            route = EngineRoute.OPENAI_REST,
            tagline = "Instruction-accurate image creation with sharp text & layout control",
            maxResolution = "1536px",
            avgSpeed = "Balanced",
            isFeatured = true,
            tags = listOf("API Key", "Text", "Realistic")
        ),
        AiModelSpec(
            id = "dall-e-3",
            displayName = "DALL·E 3",
            company = "OpenAI",
            providerId = ProviderId.OPENAI,
            mode = MediaMode.PHOTO,
            route = EngineRoute.OPENAI_REST,
            tagline = "Expressive creative scenes with rich color harmony & prompt fidelity",
            maxResolution = "1792px",
            avgSpeed = "Fast",
            tags = listOf("API Key", "Illustration", "Creative")
        ),
        AiModelSpec(
            id = "sora-turbo",
            displayName = "Sora Turbo",
            company = "OpenAI",
            providerId = ProviderId.OPENAI,
            falFallbackId = "fal-ai/sora",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "High-coherence multi-subject cinematic video synthesis",
            maxResolution = "1080p",
            avgSpeed = "Studio",
            isFeatured = true,
            tags = listOf("API Key", "Cinema", "Long Shot")
        ),

        // --- BLACK FOREST LABS ---
        AiModelSpec(
            id = "flux-pro-1.1-ultra",
            displayName = "FLUX 1.1 Pro Ultra",
            company = "Black Forest Labs",
            providerId = ProviderId.BLACK_FOREST_LABS,
            falFallbackId = "fal-ai/flux-pro/v1.1-ultra",
            mode = MediaMode.PHOTO,
            route = EngineRoute.BFL_REST,
            tagline = "Ultra 4MP raw photography aesthetic with natural skin & lens grain",
            maxResolution = "4MP",
            avgSpeed = "Fast",
            isFeatured = true,
            tags = listOf("API Key", "4MP", "Raw Photo")
        ),
        AiModelSpec(
            id = "flux-pro-1.1",
            displayName = "FLUX 1.1 Pro",
            company = "Black Forest Labs",
            providerId = ProviderId.BLACK_FOREST_LABS,
            falFallbackId = "fal-ai/flux-pro/v1.1",
            mode = MediaMode.PHOTO,
            route = EngineRoute.BFL_REST,
            tagline = "Flagship prompt adherence and speed for studio design workflows",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("API Key", "Pro", "Balanced")
        ),
        AiModelSpec(
            id = "flux-dev",
            displayName = "FLUX.1 Dev",
            company = "Black Forest Labs",
            providerId = ProviderId.BLACK_FOREST_LABS,
            falFallbackId = "fal-ai/flux/dev",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Open-weight creative powerhouse for stylized & artistic frames",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("Open Weight", "Artistic")
        ),
        AiModelSpec(
            id = "flux-schnell",
            displayName = "FLUX.1 Schnell",
            company = "Black Forest Labs",
            providerId = ProviderId.BLACK_FOREST_LABS,
            falFallbackId = "fal-ai/flux/schnell",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Sub-second 4-step distilled generator for rapid concepting",
            maxResolution = "1024px",
            avgSpeed = "Ultra Fast",
            tags = listOf("4-Step", "Rapid")
        ),

        // --- STABILITY AI ---
        AiModelSpec(
            id = "sd3.5-large",
            displayName = "SD 3.5 Large",
            company = "Stability AI",
            providerId = ProviderId.STABILITY_AI,
            mode = MediaMode.PHOTO,
            route = EngineRoute.STABILITY_REST,
            tagline = "8B MMDiT architecture with rich composition and artistic range",
            maxResolution = "1024px",
            avgSpeed = "Balanced",
            tags = listOf("API Key", "MMDiT", "Versatile")
        ),
        AiModelSpec(
            id = "sd3.5-medium",
            displayName = "SD 3.5 Medium",
            company = "Stability AI",
            providerId = ProviderId.STABILITY_AI,
            mode = MediaMode.PHOTO,
            route = EngineRoute.STABILITY_REST,
            tagline = "Compact fast Diffusion Transformer balancing speed and detail",
            maxResolution = "1024px",
            avgSpeed = "Fast",
            tags = listOf("API Key", "Fast")
        ),
        AiModelSpec(
            id = "stable-image-ultra",
            displayName = "Stable Image Ultra",
            company = "Stability AI",
            providerId = ProviderId.STABILITY_AI,
            mode = MediaMode.PHOTO,
            route = EngineRoute.STABILITY_REST,
            tagline = "Photoreal high-contrast editorial lighting & crisp textures",
            maxResolution = "2K",
            avgSpeed = "Quality",
            tags = listOf("API Key", "Editorial")
        ),
        AiModelSpec(
            id = "stable-video-diffusion",
            displayName = "Stable Video Diffusion",
            company = "Stability AI",
            providerId = ProviderId.STABILITY_AI,
            falFallbackId = "fal-ai/fast-svd",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Smooth atmospheric motion synthesis for short creative loops",
            maxResolution = "1024p",
            avgSpeed = "Balanced",
            tags = listOf("Loop", "Atmospheric")
        ),

        // --- IDEOGRAM ---
        AiModelSpec(
            id = "V_2_TURBO",
            displayName = "Ideogram v3",
            company = "Ideogram",
            providerId = ProviderId.IDEOGRAM,
            falFallbackId = "fal-ai/ideogram/v3",
            mode = MediaMode.PHOTO,
            route = EngineRoute.IDEOGRAM_REST,
            tagline = "Best-in-class poster design, logos, and crisp multi-line text",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("API Key", "Logos", "Posters")
        ),
        AiModelSpec(
            id = "V_2A_TURBO",
            displayName = "Ideogram v2 Turbo",
            company = "Ideogram",
            providerId = ProviderId.IDEOGRAM,
            falFallbackId = "fal-ai/ideogram/v2/turbo",
            mode = MediaMode.PHOTO,
            route = EngineRoute.IDEOGRAM_REST,
            tagline = "Rapid graphic layouts, stickers, and typography iterations",
            maxResolution = "1024px",
            avgSpeed = "Ultra Fast",
            tags = listOf("API Key", "Rapid", "Text")
        ),

        // --- RECRAFT ---
        AiModelSpec(
            id = "recraft-v3",
            displayName = "Recraft V3",
            company = "Recraft",
            providerId = ProviderId.RECRAFT,
            falFallbackId = "fal-ai/recraft-v3",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Brand-consistent design assets, editorial art, and long text",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("Brand", "Design")
        ),
        AiModelSpec(
            id = "recraft-v3-svg",
            displayName = "Recraft V3 Vector",
            company = "Recraft",
            providerId = ProviderId.RECRAFT,
            falFallbackId = "fal-ai/recraft-v3",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Clean flat icons, geometric emblems, and crisp vector illustrations",
            maxResolution = "Vector",
            avgSpeed = "Fast",
            tags = listOf("Icons", "Flat Vector")
        ),

        // --- MIDJOURNEY (PROXY) ---
        AiModelSpec(
            id = "midjourney-v7",
            displayName = "Midjourney v7",
            company = "Midjourney",
            providerId = ProviderId.MIDJOURNEY_PROXY,
            mode = MediaMode.PHOTO,
            route = EngineRoute.CUSTOM_ENDPOINT,
            tagline = "Signature painterly film grading & dramatic compositions (via proxy)",
            maxResolution = "2K",
            avgSpeed = "Quality",
            tags = listOf("Proxy", "Artistic", "Cinema")
        ),
        AiModelSpec(
            id = "midjourney-niji-6",
            displayName = "Midjourney Niji 6",
            company = "Midjourney",
            providerId = ProviderId.MIDJOURNEY_PROXY,
            mode = MediaMode.PHOTO,
            route = EngineRoute.CUSTOM_ENDPOINT,
            tagline = "Vibrant anime, manga & expressive fantasy character styling",
            maxResolution = "2K",
            avgSpeed = "Quality",
            tags = listOf("Proxy", "Anime", "Fantasy")
        ),

        // --- RUNWAY ---
        AiModelSpec(
            id = "runway-gen-4-turbo",
            displayName = "Runway Gen-4 Turbo",
            company = "Runway",
            providerId = ProviderId.RUNWAY,
            falFallbackId = "fal-ai/runway-gen3/turbo/image-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Consistent characters & camera motion built for fast storytelling",
            maxResolution = "1080p",
            avgSpeed = "Fast",
            isFeatured = true,
            tags = listOf("Camera", "Consistent")
        ),
        AiModelSpec(
            id = "runway-gen-3-alpha",
            displayName = "Runway Gen-3 Alpha",
            company = "Runway",
            providerId = ProviderId.RUNWAY,
            falFallbackId = "fal-ai/runway-gen3/turbo/image-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Expressive human emotion & rich filmic color response",
            maxResolution = "1080p",
            avgSpeed = "Quality",
            tags = listOf("Film", "Portraits")
        ),
        AiModelSpec(
            id = "runway-gen-4-image",
            displayName = "Runway Gen-4 Image",
            company = "Runway",
            providerId = ProviderId.RUNWAY,
            falFallbackId = "fal-ai/flux-pro/v1.1",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Keyframe concept stills matched directly to Gen-4 video grading",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("Storyboard", "Keyframe")
        ),

        // --- LUMA AI ---
        AiModelSpec(
            id = "luma-ray-2",
            displayName = "Luma Ray 2",
            company = "Luma AI",
            providerId = ProviderId.LUMA,
            falFallbackId = "fal-ai/luma-dream-machine/ray-2",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Natural fluid motion & realistic environmental lighting transitions",
            maxResolution = "1080p",
            avgSpeed = "Balanced",
            tags = listOf("Fluid", "Nature")
        ),
        AiModelSpec(
            id = "luma-photon-1",
            displayName = "Luma Photon 1",
            company = "Luma AI",
            providerId = ProviderId.LUMA,
            falFallbackId = "fal-ai/luma-photon",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "High-efficiency photoreal lighting engine tuned for rapid iteration",
            maxResolution = "2K",
            avgSpeed = "Ultra Fast",
            tags = listOf("Lighting", "Rapid")
        ),

        // --- KLING / KUAISHOU ---
        AiModelSpec(
            id = "kling-2.0-master",
            displayName = "Kling 2.0 Master",
            company = "Kling AI",
            providerId = ProviderId.KLING,
            falFallbackId = "fal-ai/kling-video/v2/master/text-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Flagship dynamic action physics & multi-second cinematic sequences",
            maxResolution = "1080p",
            avgSpeed = "Studio",
            isFeatured = true,
            tags = listOf("Action", "10s", "Cinema")
        ),
        AiModelSpec(
            id = "kling-1.6-pro",
            displayName = "Kling 1.6 Pro",
            company = "Kling AI",
            providerId = ProviderId.KLING,
            falFallbackId = "fal-ai/kling-video/v1.6/pro/text-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Smooth facial acting and dramatic slow-motion pan shots",
            maxResolution = "1080p",
            avgSpeed = "Balanced",
            tags = listOf("Portraits", "Slow-Mo")
        ),
        AiModelSpec(
            id = "kolors-1.5",
            displayName = "Kolors 1.5",
            company = "Kling AI",
            providerId = ProviderId.KLING,
            falFallbackId = "fal-ai/kolors",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Vibrant bilingual aesthetic with rich portrait & cultural detail",
            maxResolution = "1024px",
            avgSpeed = "Fast",
            tags = listOf("Portrait", "Color")
        ),

        // --- MINIMAX / HAILUO ---
        AiModelSpec(
            id = "hailuo-video-01",
            displayName = "Hailuo Video-01",
            company = "MiniMax",
            providerId = ProviderId.MINIMAX,
            falFallbackId = "fal-ai/minimax-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Expressive character choreography & lively lighting dynamics",
            maxResolution = "720p",
            avgSpeed = "Balanced",
            tags = listOf("Characters", "Expressive")
        ),
        AiModelSpec(
            id = "minimax-image-01",
            displayName = "MiniMax Image-01",
            company = "MiniMax",
            providerId = ProviderId.MINIMAX,
            falFallbackId = "fal-ai/minimax/image-01",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Balanced commercial stills & clean fashion lookbooks",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("Fashion", "Clean")
        ),

        // --- PIKA LABS ---
        AiModelSpec(
            id = "pika-2.2",
            displayName = "Pika 2.2",
            company = "Pika Labs",
            providerId = ProviderId.PIKA,
            falFallbackId = "fal-ai/pika/v2.2/text-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Playful visual effects, dramatic scene transitions & keyframe control",
            maxResolution = "1080p",
            avgSpeed = "Fast",
            tags = listOf("VFX", "Social")
        ),
        AiModelSpec(
            id = "pika-1.5-turbo",
            displayName = "Pika 1.5 Turbo",
            company = "Pika Labs",
            providerId = ProviderId.PIKA,
            falFallbackId = "fal-ai/pika/v2/turbo/text-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Rapid short clips ideal for reels, hooks & quick storyboards",
            maxResolution = "720p",
            avgSpeed = "Ultra Fast",
            tags = listOf("Reels", "Rapid")
        ),

        // --- BYTEDANCE ---
        AiModelSpec(
            id = "seedream-3.0",
            displayName = "Seedream 3.0",
            company = "ByteDance",
            providerId = ProviderId.BYTEDANCE,
            falFallbackId = "fal-ai/bytedance/seedream/v3/text-to-image",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Native 2K photorealism with strong bilingual typography rendering",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("2K Native", "Typography")
        ),
        AiModelSpec(
            id = "seedance-1.0-pro",
            displayName = "Seedance 1.0 Pro",
            company = "ByteDance",
            providerId = ProviderId.BYTEDANCE,
            falFallbackId = "fal-ai/bytedance/seedance/v1/pro/text-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Multi-shot narrative continuity with crisp camera transitions",
            maxResolution = "1080p",
            avgSpeed = "Balanced",
            tags = listOf("Multi-Shot", "1080p")
        ),
        AiModelSpec(
            id = "seaweed-7b-video",
            displayName = "Seaweed 7B Video",
            company = "ByteDance",
            providerId = ProviderId.BYTEDANCE,
            falFallbackId = "fal-ai/bytedance/seedance/v1/lite/text-to-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Efficient compact motion generator for rapid video drafts",
            maxResolution = "720p",
            avgSpeed = "Fast",
            tags = listOf("Efficient", "Draft")
        ),

        // --- ALIBABA / QWEN & WAN ---
        AiModelSpec(
            id = "wan-2.1-t2v-14b",
            displayName = "Wan 2.1 T2V 14B",
            company = "Alibaba Wan",
            providerId = ProviderId.ALIBABA,
            falFallbackId = "fal-ai/wan-t2v",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Leading open-weight 14B video model with fluid cinematic motion",
            maxResolution = "720p",
            avgSpeed = "Balanced",
            isFeatured = true,
            tags = listOf("Open Weight", "14B", "Motion")
        ),
        AiModelSpec(
            id = "wan-2.1-turbo",
            displayName = "Wan 2.1 Turbo",
            company = "Alibaba Wan",
            providerId = ProviderId.ALIBABA,
            falFallbackId = "fal-ai/wan-t2v",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Accelerated Wan video pipeline for rapid previews & social clips",
            maxResolution = "480p",
            avgSpeed = "Ultra Fast",
            tags = listOf("Open Weight", "Rapid")
        ),
        AiModelSpec(
            id = "qwen-image-1",
            displayName = "Qwen Image 1",
            company = "Alibaba Qwen",
            providerId = ProviderId.ALIBABA,
            falFallbackId = "fal-ai/qwen-image",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Multilingual poster & scene synthesizer with sharp layout logic",
            maxResolution = "2K",
            avgSpeed = "Fast",
            tags = listOf("Multilingual", "Posters")
        ),

        // --- xAI ---
        AiModelSpec(
            id = "grok-aurora",
            displayName = "Grok Aurora",
            company = "xAI",
            providerId = ProviderId.XAI,
            mode = MediaMode.PHOTO,
            route = EngineRoute.OPENAI_REST,
            tagline = "Autoregressive photoreal generator for bold portraits & editorial shots",
            maxResolution = "1024px",
            avgSpeed = "Fast",
            tags = listOf("API Key", "Photoreal")
        ),

        // --- TENCENT / HUNYUAN ---
        AiModelSpec(
            id = "hunyuan-video",
            displayName = "HunyuanVideo",
            company = "Tencent",
            providerId = ProviderId.TENCENT,
            falFallbackId = "fal-ai/hunyuan-video",
            mode = MediaMode.VIDEO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Open-source film-grade motion synthesis with natural lighting",
            maxResolution = "720p",
            avgSpeed = "Quality",
            tags = listOf("Open Source", "Lighting")
        ),
        AiModelSpec(
            id = "hunyuan-dit-1.2",
            displayName = "Hunyuan DiT 1.2",
            company = "Tencent",
            providerId = ProviderId.TENCENT,
            falFallbackId = "fal-ai/hunyuan-dit",
            mode = MediaMode.PHOTO,
            route = EngineRoute.FAL_GATEWAY,
            tagline = "Balanced cultural illustration & clean scenic landscape synthesis",
            maxResolution = "1024px",
            avgSpeed = "Fast",
            tags = listOf("Artistic", "Landscape")
        ),

        // --- ADOBE FIREFLY ---
        AiModelSpec(
            id = "firefly-image-4",
            displayName = "Firefly Image 4",
            company = "Adobe",
            providerId = ProviderId.ADOBE,
            mode = MediaMode.PHOTO,
            route = EngineRoute.CUSTOM_ENDPOINT,
            tagline = "Commercial-safe product photography & studio packshot aesthetics",
            maxResolution = "2K",
            avgSpeed = "Balanced",
            tags = listOf("Commercial", "Product")
        ),

        // --- CUSTOM SELF-HOSTED / COMFYUI / PROXY ---
        AiModelSpec(
            id = "custom-model",
            displayName = "Custom Endpoint Model",
            company = "Custom API",
            providerId = ProviderId.CUSTOM,
            mode = MediaMode.PHOTO,
            route = EngineRoute.CUSTOM_ENDPOINT,
            tagline = "Connect your own OpenAI-compatible server, LiteLLM or cloud proxy",
            maxResolution = "Custom",
            avgSpeed = "Custom",
            tags = listOf("BYO Server", "Proxy")
        )
    )

    val companies: List<String> = allModels.map { it.company }.distinct()

    fun findById(id: String): AiModelSpec =
        allModels.firstOrNull { it.id == id } ?: allModels.first()

    val configurableProviders: List<ProviderId> = listOf(
        ProviderId.OPENAI,
        ProviderId.BLACK_FOREST_LABS,
        ProviderId.STABILITY_AI,
        ProviderId.FAL_AI,
        ProviderId.REPLICATE,
        ProviderId.IDEOGRAM,
        ProviderId.RECRAFT,
        ProviderId.RUNWAY,
        ProviderId.LUMA,
        ProviderId.KLING,
        ProviderId.MINIMAX,
        ProviderId.PIKA,
        ProviderId.BYTEDANCE,
        ProviderId.ALIBABA,
        ProviderId.GOOGLE_VEO,
        ProviderId.XAI,
        ProviderId.TENCENT,
        ProviderId.ADOBE,
        ProviderId.MIDJOURNEY_PROXY,
        ProviderId.CUSTOM
    )

    val inspirations: List<PromptInspiration> = listOf(
        PromptInspiration(
            id = "insp_studio",
            titleEn = "Himalayan Sky Studio",
            titleHi = "हिमालयी स्काई स्टूडियो",
            prompt = "Ultra cinematic futuristic film studio control room floating above misty Himalayan peaks at golden hour, warm amber rim light colliding with soft teal fog, anamorphic lens flare",
            mode = MediaMode.VIDEO,
            style = StylePreset.CINEMATIC,
            drawableResName = "img_hero_studio_1798446824358"
        ),
        PromptInspiration(
            id = "insp_temple",
            titleEn = "Golden Sunrise Temple",
            titleHi = "सूर्योदय मंदिर",
            prompt = "Ancient sandstone Indian temple courtyard at golden sunrise, floating pink lotus petals on a mirror reflection pool, warm volumetric god rays, crisp architectural detail",
            mode = MediaMode.PHOTO,
            style = StylePreset.HERITAGE,
            drawableResName = "img_sample_temple_1798446826010"
        ),
        PromptInspiration(
            id = "insp_cyber",
            titleEn = "Neon Rain Tram",
            titleHi = "नियॉन रेन ट्राम",
            prompt = "Neon-lit futuristic Tokyo alleyway after rain with crisp glowing teal and coral reflections on wet cobblestones, sleek hovering tram gliding through mist, cinematic depth",
            mode = MediaMode.VIDEO,
            style = StylePreset.CYBERPUNK,
            drawableResName = "img_sample_cyber_1798446825549"
        ),
        PromptInspiration(
            id = "insp_ocean",
            titleEn = "Bioluminescent Milky Way",
            titleHi = "चमकती रात और लहरें",
            prompt = "Majestic bioluminescent blue ocean waves crashing under a glowing Milky Way galaxy sky on volcanic black sand beach, warm horizon glow, long exposure fine art",
            mode = MediaMode.PHOTO,
            style = StylePreset.PHOTOREAL,
            drawableResName = "img_sample_ocean_1798446843942"
        )
    )
}
