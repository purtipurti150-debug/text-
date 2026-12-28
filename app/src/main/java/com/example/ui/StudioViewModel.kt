package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.CreationEntity
import com.example.data.db.KalaDatabase
import com.example.data.engine.FirebaseAiEngine
import com.example.data.engine.MediaExporter
import com.example.data.engine.NetworkMonitor
import com.example.data.engine.OfflineRenderer
import com.example.data.engine.ThirdPartyApiEngine
import com.example.data.model.AiModelSpec
import com.example.data.model.AppLanguage
import com.example.data.model.AspectOption
import com.example.data.model.CameraMotion
import com.example.data.model.EngineRoute
import com.example.data.model.MediaMode
import com.example.data.model.ModelCatalog
import com.example.data.model.PromptInspiration
import com.example.data.model.ProviderId
import com.example.data.model.StylePreset
import com.example.data.preferences.StudioPreferences
import com.example.data.preferences.StudioSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "StudioViewModel"

enum class AppTab {
    STUDIO, MODELS, GALLERY, KEYS
}

sealed interface GenerationStatus {
    data object Idle : GenerationStatus
    data class Loading(val stepLabel: String) : GenerationStatus
    data class Success(val creation: CreationEntity) : GenerationStatus
    data class Error(
        val message: String,
        val missingKeyProvider: ProviderId? = null,
        val suggestOffline: Boolean = false
    ) : GenerationStatus
}

data class StudioUiState(
    val activeTab: AppTab = AppTab.STUDIO,
    val mediaMode: MediaMode = MediaMode.PHOTO,
    val prompt: String = "",
    val negativePrompt: String = "",
    val selectedStyle: StylePreset = StylePreset.CINEMATIC,
    val selectedAspect: AspectOption = AspectOption.LANDSCAPE,
    val selectedResolution: String = "1K",
    val selectedDurationSec: Int = 6,
    val selectedCameraMotion: CameraMotion = CameraMotion.ZOOM_IN,
    val selectedPhotoModelId: String = "gemini-nano-banana-2.1",
    val selectedVideoModelId: String = "kala-offline-motion",
    val isEnhancingPrompt: Boolean = false,
    val generationStatus: GenerationStatus = GenerationStatus.Idle,
    val focusedProviderForKeyEntry: ProviderId? = null,
    val snackbarMessage: String? = null,
    val selectedCreationForDetail: CreationEntity? = null
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val db = KalaDatabase.getInstance(application)
    private val creationDao = db.creationDao()
    private val prefs = StudioPreferences(application)
    private val networkMonitor = NetworkMonitor(application)
    private val firebaseAiEngine = FirebaseAiEngine()
    private val thirdPartyApiEngine = ThirdPartyApiEngine()

    val settings: StateFlow<StudioSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioSettings()
    )

    val isNetworkConnected: StateFlow<Boolean> = networkMonitor.isConnected

    val creations: StateFlow<List<CreationEntity>> = creationDao.observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            seedShowcaseIfEmpty()
        }
        viewModelScope.launch {
            prefs.settingsFlow.collect { s ->
                _uiState.update { cur ->
                    cur.copy(
                        selectedPhotoModelId = s.lastPhotoModelId,
                        selectedVideoModelId = s.lastVideoModelId
                    )
                }
            }
        }
    }

    private suspend fun seedShowcaseIfEmpty() {
        if (creationDao.count() > 0) return
        val now = System.currentTimeMillis()
        val samples = ModelCatalog.inspirations.mapIndexed { idx, insp ->
            CreationEntity(
                prompt = insp.prompt,
                modelId = if (insp.mode == MediaMode.VIDEO) "veo-3" else "gemini-nano-banana-2.1",
                modelName = if (insp.mode == MediaMode.VIDEO) "Veo 3 Cinema" else "Nano Banana 2.1",
                company = "Google",
                mode = insp.mode.name,
                aspectLabel = if (idx == 0) "16:9" else "4:3",
                styleId = insp.style.id,
                cameraMotionId = if (idx % 2 == 0) CameraMotion.ZOOM_IN.id else CameraMotion.PAN_RIGHT.id,
                durationSec = 6,
                isOfflineRender = false,
                isFavorite = idx < 2,
                isSample = true,
                drawableResName = insp.drawableResName,
                createdAt = now - (idx + 1) * 60_000L
            )
        }
        samples.forEach { creationDao.insert(it) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                focusedProviderForKeyEntry = if (tab == AppTab.KEYS) it.focusedProviderForKeyEntry else null
            )
        }
    }

    fun setMediaMode(mode: MediaMode) {
        _uiState.update { it.copy(mediaMode = mode, generationStatus = GenerationStatus.Idle) }
    }

    fun updatePrompt(value: String) {
        _uiState.update { it.copy(prompt = value) }
    }

    fun updateNegativePrompt(value: String) {
        _uiState.update { it.copy(negativePrompt = value) }
    }

    fun selectStyle(style: StylePreset) {
        _uiState.update { it.copy(selectedStyle = style) }
    }

    fun selectAspect(aspect: AspectOption) {
        _uiState.update { it.copy(selectedAspect = aspect) }
    }

    fun selectResolution(res: String) {
        _uiState.update { it.copy(selectedResolution = res) }
    }

    fun selectDuration(sec: Int) {
        _uiState.update { it.copy(selectedDurationSec = sec) }
    }

    fun selectCameraMotion(motion: CameraMotion) {
        _uiState.update { it.copy(selectedCameraMotion = motion) }
    }

    fun selectModel(model: AiModelSpec, jumpToStudio: Boolean = true) {
        viewModelScope.launch {
            if (model.mode == MediaMode.PHOTO) {
                prefs.setLastPhotoModel(model.id)
            } else {
                prefs.setLastVideoModel(model.id)
            }
        }
        _uiState.update { cur ->
            cur.copy(
                mediaMode = model.mode,
                selectedPhotoModelId = if (model.mode == MediaMode.PHOTO) model.id else cur.selectedPhotoModelId,
                selectedVideoModelId = if (model.mode == MediaMode.VIDEO) model.id else cur.selectedVideoModelId,
                activeTab = if (jumpToStudio) AppTab.STUDIO else cur.activeTab,
                generationStatus = GenerationStatus.Idle
            )
        }
    }

    fun applyInspiration(inspiration: PromptInspiration) {
        _uiState.update {
            it.copy(
                prompt = inspiration.prompt,
                mediaMode = inspiration.mode,
                selectedStyle = inspiration.style,
                activeTab = AppTab.STUDIO
            )
        }
    }

    fun remixCreation(entity: CreationEntity) {
        val mode = if (entity.mode == MediaMode.VIDEO.name) MediaMode.VIDEO else MediaMode.PHOTO
        val style = StylePreset.entries.firstOrNull { it.id == entity.styleId } ?: StylePreset.CINEMATIC
        val aspect = AspectOption.entries.firstOrNull { it.label == entity.aspectLabel } ?: AspectOption.LANDSCAPE
        val motion = CameraMotion.entries.firstOrNull { it.id == entity.cameraMotionId } ?: CameraMotion.ZOOM_IN
        _uiState.update {
            it.copy(
                prompt = entity.prompt,
                negativePrompt = entity.negativePrompt,
                mediaMode = mode,
                selectedStyle = style,
                selectedAspect = aspect,
                selectedCameraMotion = motion,
                selectedDurationSec = entity.durationSec,
                selectedCreationForDetail = null,
                activeTab = AppTab.STUDIO
            )
        }
    }

    fun openCreationDetail(entity: CreationEntity?) {
        _uiState.update { it.copy(selectedCreationForDetail = entity) }
    }

    fun toggleFavorite(entity: CreationEntity) {
        viewModelScope.launch {
            val updatedFav = !entity.isFavorite
            creationDao.updateFavorite(entity.id, updatedFav)
            _uiState.update { cur ->
                if (cur.selectedCreationForDetail?.id == entity.id) {
                    cur.copy(selectedCreationForDetail = entity.copy(isFavorite = updatedFav))
                } else cur
            }
        }
    }

    fun deleteCreation(entity: CreationEntity) {
        viewModelScope.launch {
            creationDao.deleteById(entity.id)
            _uiState.update {
                it.copy(
                    selectedCreationForDetail = null,
                    snackbarMessage = if (settings.value.language == AppLanguage.HINDI) {
                        "क्रिएशन हटाया गया"
                    } else {
                        "Creation deleted"
                    }
                )
            }
        }
    }

    fun exportToPhotos(entity: CreationEntity) {
        viewModelScope.launch {
            val res = MediaExporter.saveCreationToPhotos(
                getApplication(),
                entity.localImagePath,
                entity.drawableResName
            )
            res.onSuccess {
                showSnackbar(
                    if (settings.value.language == AppLanguage.HINDI) "गैलरी में सेव हो गया!"
                    else "Saved to Photos/KalaStudio!"
                )
            }.onFailure { err ->
                showSnackbar(err.localizedMessage ?: "Export failed")
            }
        }
    }

    fun shareCreation(entity: CreationEntity) {
        viewModelScope.launch {
            try {
                MediaExporter.shareCreation(
                    getApplication(),
                    entity.prompt,
                    entity.localImagePath,
                    entity.drawableResName
                )
            } catch (e: Exception) {
                showSnackbar(e.localizedMessage ?: "Could not share")
            }
        }
    }

    fun toggleOfflineMode(forcedOffline: Boolean) {
        viewModelScope.launch {
            prefs.setOfflineModeForced(forcedOffline)
            if (forcedOffline) {
                val curMode = _uiState.value.mediaMode
                val targetOfflineModel = if (curMode == MediaMode.VIDEO) "kala-offline-motion" else "kala-offline-painter"
                _uiState.update {
                    it.copy(
                        selectedPhotoModelId = "kala-offline-painter",
                        selectedVideoModelId = "kala-offline-motion",
                        generationStatus = GenerationStatus.Idle
                    )
                }
                showSnackbar(
                    if (settings.value.language == AppLanguage.HINDI) {
                        "ऑफलाइन मोड चालू — लोकल इंजन तैयार है ($targetOfflineModel)"
                    } else {
                        "Offline Mode ON — on-device renderer ready"
                    }
                )
            } else {
                showSnackbar(
                    if (settings.value.language == AppLanguage.HINDI) "ऑनलाइन मोड चालू"
                    else "Online Mode ON"
                )
            }
        }
    }

    fun switchToOfflineAndGenerate() {
        viewModelScope.launch {
            prefs.setOfflineModeForced(true)
            val modelId = if (_uiState.value.mediaMode == MediaMode.VIDEO) {
                "kala-offline-motion"
            } else {
                "kala-offline-painter"
            }
            _uiState.update {
                it.copy(
                    selectedPhotoModelId = if (_uiState.value.mediaMode == MediaMode.PHOTO) modelId else it.selectedPhotoModelId,
                    selectedVideoModelId = if (_uiState.value.mediaMode == MediaMode.VIDEO) modelId else it.selectedVideoModelId
                )
            }
            generate()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(language) }
    }

    fun saveApiKey(providerId: ProviderId, key: String) {
        viewModelScope.launch {
            prefs.saveApiKey(providerId, key)
            showSnackbar(
                if (key.isBlank()) "${providerId.companyName} key removed"
                else "${providerId.companyName} key saved encrypted"
            )
        }
    }

    fun saveCustomBaseUrl(providerId: ProviderId, url: String) {
        viewModelScope.launch {
            prefs.saveCustomBaseUrl(providerId, url)
            showSnackbar("${providerId.companyName} endpoint updated")
        }
    }

    fun jumpToProviderKey(providerId: ProviderId) {
        _uiState.update {
            it.copy(
                activeTab = AppTab.KEYS,
                focusedProviderForKeyEntry = providerId
            )
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun currentActiveModel(): AiModelSpec {
        val st = _uiState.value
        return ModelCatalog.findById(
            if (st.mediaMode == MediaMode.PHOTO) st.selectedPhotoModelId else st.selectedVideoModelId
        )
    }

    fun isModelKeyReady(model: AiModelSpec, currentSettings: StudioSettings): Boolean {
        if (!model.providerId.requiresKey || model.isBuiltInFree || model.supportsOffline) return true
        return when (model.route) {
            EngineRoute.FAL_GATEWAY -> currentSettings.hasKeyFor(ProviderId.FAL_AI) || currentSettings.hasKeyFor(model.providerId)
            EngineRoute.BFL_REST -> currentSettings.hasKeyFor(ProviderId.BLACK_FOREST_LABS) || currentSettings.hasKeyFor(ProviderId.FAL_AI)
            EngineRoute.IDEOGRAM_REST -> currentSettings.hasKeyFor(ProviderId.IDEOGRAM) || currentSettings.hasKeyFor(ProviderId.FAL_AI)
            EngineRoute.CUSTOM_ENDPOINT -> currentSettings.getCustomUrl(model.providerId).isNotBlank()
            else -> currentSettings.hasKeyFor(model.providerId)
        }
    }

    fun enhancePromptWithAi() {
        val state = _uiState.value
        val currentPrompt = state.prompt.trim()
        if (currentPrompt.isBlank()) {
            showSnackbar(
                if (settings.value.language == AppLanguage.HINDI) "पहले छोटा प्रॉम्प्ट लिखें"
                else "Enter a short prompt first"
            )
            return
        }
        val effectiveOffline = settings.value.isOfflineModeForced || !isNetworkConnected.value
        if (effectiveOffline) {
            // Deterministic local prompt polish when offline
            val styleSuffix = state.selectedStyle.promptSuffix.ifBlank { "balanced natural lighting, crisp composition" }
            val extra = if (state.mediaMode == MediaMode.VIDEO) {
                "smooth ${state.selectedCameraMotion.labelEn.lowercase()} camera movement, golden atmospheric depth"
            } else {
                "sharp foreground focus, rich editorial color grading"
            }
            _uiState.update { it.copy(prompt = "$currentPrompt, $styleSuffix, $extra") }
            showSnackbar("Enhanced locally (Offline)")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isEnhancingPrompt = true) }
            try {
                val improved = firebaseAiEngine.enhancePrompt(
                    rawPrompt = currentPrompt,
                    isVideo = state.mediaMode == MediaMode.VIDEO,
                    styleHint = state.selectedStyle.promptSuffix
                )
                _uiState.update { it.copy(prompt = improved, isEnhancingPrompt = false) }
                showSnackbar("Prompt enhanced with Gemini!")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Prompt enhancer timed out", e)
                _uiState.update { it.copy(isEnhancingPrompt = false) }
                showSnackbar("Prompt enhancer timed out. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Prompt enhancement failed", e)
                _uiState.update { it.copy(isEnhancingPrompt = false) }
                showSnackbar(e.localizedMessage ?: "Enhancer failed")
            }
        }
    }

    fun generate() {
        val state = _uiState.value
        val s = settings.value
        val rawPrompt = state.prompt.trim()
        if (rawPrompt.isBlank()) {
            showSnackbar(
                if (s.language == AppLanguage.HINDI) "कृपया प्रॉम्प्ट दर्ज करें"
                else "Please enter a prompt to generate"
            )
            return
        }

        val model = currentActiveModel()
        val fullPrompt = if (state.selectedStyle.promptSuffix.isNotBlank()) {
            "$rawPrompt, ${state.selectedStyle.promptSuffix}"
        } else {
            rawPrompt
        }

        val effectiveOffline = s.isOfflineModeForced || !isNetworkConnected.value

        // Route 1: On-Device Offline Renderer (always works offline or online!)
        if (model.supportsOffline) {
            viewModelScope.launch {
                _uiState.update { it.copy(generationStatus = GenerationStatus.Loading("Rendering locally on device...")) }
                try {
                    val file = OfflineRenderer.renderToLocalFile(
                        context = getApplication(),
                        prompt = rawPrompt,
                        modelId = model.id,
                        style = state.selectedStyle,
                        aspect = state.selectedAspect,
                        isVideoKeyframe = state.mediaMode == MediaMode.VIDEO
                    )
                    val entity = CreationEntity(
                        prompt = rawPrompt,
                        negativePrompt = state.negativePrompt,
                        modelId = model.id,
                        modelName = model.displayName,
                        company = model.company,
                        mode = state.mediaMode.name,
                        aspectLabel = state.selectedAspect.label,
                        styleId = state.selectedStyle.id,
                        cameraMotionId = state.selectedCameraMotion.id,
                        durationSec = state.selectedDurationSec,
                        isOfflineRender = true,
                        localImagePath = file.absolutePath
                    )
                    val insertedId = creationDao.insert(entity)
                    val saved = entity.copy(id = insertedId)
                    _uiState.update { it.copy(generationStatus = GenerationStatus.Success(saved)) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Offline render failed", e)
                    _uiState.update {
                        it.copy(generationStatus = GenerationStatus.Error(e.localizedMessage ?: "Offline render failed."))
                    }
                }
            }
            return
        }

        // If user is offline and selected a cloud model, surface transparent notice + quick switch button
        if (effectiveOffline) {
            _uiState.update {
                it.copy(
                    generationStatus = GenerationStatus.Error(
                        message = if (s.language == AppLanguage.HINDI) {
                            "${model.displayName} के लिए इंटरनेट ज़रूरी है। आप तुरंत ऑफलाइन इंजन पर स्विच कर सकते हैं।"
                        } else {
                            "${model.displayName} requires an internet connection. Turn off Offline Mode or render locally with Kala Offline."
                        },
                        suggestOffline = true
                    )
                )
            }
            return
        }

        // Route 2: Built-in Google Gemini / Nano Banana (Firebase AI Logic — no API key required!)
        if (model.route == EngineRoute.FIREBASE_AI_LOGIC) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        generationStatus = GenerationStatus.Loading(
                            "Synthesizing with ${model.displayName} (may take 30–60s)..."
                        )
                    )
                }
                try {
                    val file = firebaseAiEngine.generateImageToFile(
                        context = getApplication(),
                        modelId = model.id,
                        prompt = fullPrompt,
                        aspect = state.selectedAspect,
                        resolutionLabel = state.selectedResolution
                    )
                    val entity = CreationEntity(
                        prompt = rawPrompt,
                        negativePrompt = state.negativePrompt,
                        modelId = model.id,
                        modelName = model.displayName,
                        company = model.company,
                        mode = MediaMode.PHOTO.name,
                        aspectLabel = state.selectedAspect.label,
                        styleId = state.selectedStyle.id,
                        isOfflineRender = false,
                        localImagePath = file.absolutePath
                    )
                    val insertedId = creationDao.insert(entity)
                    _uiState.update {
                        it.copy(generationStatus = GenerationStatus.Success(entity.copy(id = insertedId)))
                    }
                } catch (e: TimeoutCancellationException) {
                    Log.e(TAG, "Firebase AI image generation timed out", e)
                    _uiState.update {
                        it.copy(
                            generationStatus = GenerationStatus.Error(
                                message = "Image generation timed out after 60 seconds. Please retry.",
                                suggestOffline = true
                            )
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Firebase AI image generation failed", e)
                    _uiState.update {
                        it.copy(
                            generationStatus = GenerationStatus.Error(
                                message = e.localizedMessage ?: "Firebase AI generation failed.",
                                suggestOffline = true
                            )
                        )
                    }
                }
            }
            return
        }

        // Route 3: Third-Party Cloud Provider API Key Route
        if (!isModelKeyReady(model, s)) {
            val targetProvider = if (model.route == EngineRoute.FAL_GATEWAY) ProviderId.FAL_AI else model.providerId
            _uiState.update {
                it.copy(
                    generationStatus = GenerationStatus.Error(
                        message = if (s.language == AppLanguage.HINDI) {
                            "${model.displayName} चलाने के लिए ${targetProvider.companyName} API key जोड़ें।"
                        } else {
                            "Add your ${targetProvider.companyName} API key to run ${model.displayName}."
                        },
                        missingKeyProvider = targetProvider,
                        suggestOffline = true
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(generationStatus = GenerationStatus.Loading("Calling ${model.company} (${model.displayName})..."))
            }
            try {
                val res = thirdPartyApiEngine.generate(
                    context = getApplication(),
                    model = model,
                    prompt = fullPrompt,
                    negativePrompt = state.negativePrompt,
                    aspect = state.selectedAspect,
                    apiKey = s.getKeyFor(model.providerId),
                    falApiKey = s.getKeyFor(ProviderId.FAL_AI),
                    customBaseUrl = s.getCustomUrl(model.providerId)
                )
                val entity = CreationEntity(
                    prompt = rawPrompt,
                    negativePrompt = state.negativePrompt,
                    modelId = model.id,
                    modelName = model.displayName,
                    company = model.company,
                    mode = model.mode.name,
                    aspectLabel = state.selectedAspect.label,
                    styleId = state.selectedStyle.id,
                    cameraMotionId = state.selectedCameraMotion.id,
                    durationSec = state.selectedDurationSec,
                    isOfflineRender = false,
                    localImagePath = res.localImageFile?.absolutePath.orEmpty(),
                    remoteVideoUrl = res.remoteVideoUrl
                )
                val insertedId = creationDao.insert(entity)
                _uiState.update {
                    it.copy(generationStatus = GenerationStatus.Success(entity.copy(id = insertedId)))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Provider API call failed", e)
                _uiState.update {
                    it.copy(
                        generationStatus = GenerationStatus.Error(
                            message = e.localizedMessage ?: "External API request failed.",
                            suggestOffline = true
                        )
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.unregister()
    }
}
