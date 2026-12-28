package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.db.CreationEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AspectOption
import com.example.data.model.CameraMotion
import com.example.data.model.MediaMode
import com.example.data.model.ModelCatalog
import com.example.data.model.PromptInspiration
import com.example.data.preferences.StudioSettings
import com.example.ui.GenerationStatus
import com.example.ui.StudioUiState
import com.example.ui.components.CreationMediaImage
import com.example.ui.components.MotionReelPreview
import com.example.ui.components.ProviderAvatarBadge
import com.example.ui.components.ShimmerGenerationCanvas
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOnPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusOfflineBg
import com.example.ui.theme.StatusOfflineViolet
import com.example.ui.theme.StatusOnlineBg
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudioScreen(
    uiState: StudioUiState,
    settings: StudioSettings,
    isNetworkConnected: Boolean,
    isModelKeyReady: Boolean,
    onSetMediaMode: (MediaMode) -> Unit,
    onPromptChange: (String) -> Unit,
    onNegativePromptChange: (String) -> Unit,
    onEnhancePrompt: () -> Unit,
    onSelectStyle: (com.example.data.model.StylePreset) -> Unit,
    onSelectAspect: (AspectOption) -> Unit,
    onSelectResolution: (String) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectCameraMotion: (CameraMotion) -> Unit,
    onOpenModelsPicker: () -> Unit,
    onToggleOffline: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onSwitchToOfflineAndGenerate: () -> Unit,
    onJumpToProviderKey: (com.example.data.model.ProviderId) -> Unit,
    onApplyInspiration: (PromptInspiration) -> Unit,
    onFavoriteCreation: (CreationEntity) -> Unit,
    onSaveCreation: (CreationEntity) -> Unit,
    onShareCreation: (CreationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = settings.language == AppLanguage.HINDI
    val effectiveOffline = settings.isOfflineModeForced || !isNetworkConnected
    val activeModel = ModelCatalog.findById(
        if (uiState.mediaMode == MediaMode.PHOTO) uiState.selectedPhotoModelId else uiState.selectedVideoModelId
    )
    var showAdvanced by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Studio Header Bar with Live Online/Offline Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kala Studio",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = SpaceGroteskFamily
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = if (isHi) {
                            "${ModelCatalog.allModels.size} AI मॉडल्स • ${ModelCatalog.companies.size} कंपनियाँ"
                        } else {
                            "${ModelCatalog.allModels.size} AI models • ${ModelCatalog.companies.size} companies"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                // Live Online / Offline Toggle Chip
                Surface(
                    onClick = { onToggleOffline(!settings.isOfflineModeForced) },
                    shape = RoundedCornerShape(50),
                    color = if (effectiveOffline) StatusOfflineBg else StatusOnlineBg,
                    border = BorderStroke(
                        1.dp,
                        if (effectiveOffline) StatusOfflineViolet.copy(alpha = 0.55f)
                        else StatusOnlineGreen.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_offline_mode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (effectiveOffline) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                            contentDescription = "Connection mode",
                            tint = if (effectiveOffline) StatusOfflineViolet else StatusOnlineGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (effectiveOffline) {
                                if (isHi) "ऑफलाइन" else "OFFLINE"
                            } else {
                                if (isHi) "ऑनलाइन" else "ONLINE"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (effectiveOffline) StatusOfflineViolet else StatusOnlineGreen,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 2. Hero Visual Mode Switcher: Text-to-Photo | Text-to-Video
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(StudioSurface)
                    .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MediaMode.entries.forEach { mode ->
                    val selected = uiState.mediaMode == mode
                    val accent = if (mode == MediaMode.PHOTO) AmberGold else StudioCyan
                    Surface(
                        onClick = { onSetMediaMode(mode) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent.copy(alpha = 0.16f) else Color.Transparent,
                        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.55f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mode_tab_${mode.name.lowercase()}")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = if (mode == MediaMode.PHOTO) Icons.Rounded.PhotoCamera else Icons.Rounded.Videocam,
                                contentDescription = mode.labelEn,
                                tint = if (selected) accent else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (mode == MediaMode.PHOTO) {
                                    if (isHi) "टेक्स्ट → फ़ोटो" else "Text to Photo"
                                } else {
                                    if (isHi) "टेक्स्ट → वीडियो" else "Text to Video"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) TextPrimary else TextSecondary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Selected Model Quick-Picker Card
        item {
            Surface(
                onClick = onOpenModelsPicker,
                shape = RoundedCornerShape(20.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("model_picker_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProviderAvatarBadge(providerId = activeModel.providerId, size = 46.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = activeModel.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = activeModel.company,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            when {
                                activeModel.supportsOffline -> StatusBadgePill("OFFLINE", StatusOfflineViolet)
                                activeModel.isBuiltInFree -> StatusBadgePill("BUILT-IN", StatusOnlineGreen)
                                isModelKeyReady -> StatusBadgePill("KEY READY", StatusOnlineGreen)
                                else -> StatusBadgePill("KEY NEEDED", StatusWarningAmber)
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Choose model",
                        tint = TextSecondary
                    )
                }
            }
        }

        // 4. Prompt Composer Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHi) "प्रॉम्प्ट लिखें" else "CREATIVE PROMPT",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberGold
                        )
                        TextButton(
                            onClick = onEnhancePrompt,
                            enabled = !uiState.isEnhancingPrompt,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("enhance_prompt_button")
                        ) {
                            if (uiState.isEnhancingPrompt) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = StudioCyan
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Enhance prompt",
                                    tint = StudioCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHi) "AI से सुधारें" else "Enhance",
                                color = StudioCyan,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    OutlinedTextField(
                        value = uiState.prompt,
                        onValueChange = onPromptChange,
                        placeholder = {
                            Text(
                                text = if (uiState.mediaMode == MediaMode.PHOTO) {
                                    if (isHi) "जैसे: सूर्योदय के समय पहाड़ों के ऊपर बादलों में एक शाही महल..."
                                    else "A sunlit sandstone palace perched above misty Himalayan clouds, Leica 35mm..."
                                } else {
                                    if (isHi) "जैसे: बारिश में चमकती नियॉन गली से गुज़रती फ़्यूचरिस्टिक ट्रेन..."
                                    else "A sleek hovering tram gliding through a rain-lit neon Tokyo alley at dusk..."
                                },
                                color = TextMuted
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (uiState.mediaMode == MediaMode.PHOTO) AmberGold else StudioCyan,
                            unfocusedBorderColor = StudioBorder,
                            focusedContainerColor = StudioSurfaceElevated,
                            unfocusedContainerColor = StudioSurfaceElevated,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = AmberGold
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prompt_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Style Presets Strip
                    Text(
                        text = if (isHi) "स्टाइल चुनें" else "STYLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.data.model.StylePreset.entries.forEach { preset ->
                            val isSelected = uiState.selectedStyle == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectStyle(preset) },
                                label = {
                                    Text(
                                        text = if (isHi) preset.labelHi else preset.labelEn,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = StudioSurfaceElevated,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = AmberGold.copy(alpha = 0.2f),
                                    selectedLabelColor = AmberGold
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = StudioBorder,
                                    selectedBorderColor = AmberGold.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }

                    // Expandable Advanced Studio Controls
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        onClick = { showAdvanced = !showAdvanced },
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Studio controls",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isHi) "आस्पेक्ट रेशियो व कैमरा सेटिंग्स" else "Frame, Resolution & Camera",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextSecondary
                                )
                            }
                            Icon(
                                imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle controls",
                                tint = TextSecondary
                            )
                        }
                    }

                    AnimatedVisibility(visible = showAdvanced) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Aspect Ratios
                            Text(
                                text = if (isHi) "आस्पेक्ट रेशियो" else "ASPECT RATIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AspectOption.entries.forEach { opt ->
                                    val selected = uiState.selectedAspect == opt
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectAspect(opt) },
                                        label = { Text(opt.label, maxLines = 1, softWrap = false) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = StudioCyan.copy(alpha = 0.2f),
                                            selectedLabelColor = StudioCyan
                                        )
                                    )
                                }
                            }

                            if (uiState.mediaMode == MediaMode.PHOTO) {
                                Text(
                                    text = if (isHi) "रेज़ोल्यूशन" else "OUTPUT RESOLUTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("1K", "2K", "4K").forEach { res ->
                                        FilterChip(
                                            selected = uiState.selectedResolution == res,
                                            onClick = { onSelectResolution(res) },
                                            label = { Text(res, maxLines = 1) }
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = if (isHi) "वीडियो लंबाई" else "CLIP DURATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(4, 6, 8, 10).forEach { sec ->
                                        FilterChip(
                                            selected = uiState.selectedDurationSec == sec,
                                            onClick = { onSelectDuration(sec) },
                                            label = { Text("${sec}s", maxLines = 1) }
                                        )
                                    }
                                }
                                Text(
                                    text = if (isHi) "कैमरा मोशन" else "CAMERA MOTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CameraMotion.entries.forEach { motion ->
                                        FilterChip(
                                            selected = uiState.selectedCameraMotion == motion,
                                            onClick = { onSelectCameraMotion(motion) },
                                            label = {
                                                Text(
                                                    if (isHi) motion.labelHi else motion.labelEn,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            // Negative prompt
                            OutlinedTextField(
                                value = uiState.negativePrompt,
                                onValueChange = onNegativePromptChange,
                                label = {
                                    Text(if (isHi) "क्या न हो (वैकल्पिक)" else "Negative prompt (optional)")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = StudioCyan,
                                    unfocusedBorderColor = StudioBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // 5. Primary Generate Action Button
        item {
            val isGenerating = uiState.generationStatus is GenerationStatus.Loading
            val accentBrush = if (uiState.mediaMode == MediaMode.PHOTO) {
                Brush.horizontalGradient(listOf(AmberGold, Color(0xFFFFCA61)))
            } else {
                Brush.horizontalGradient(listOf(StudioCyan, Color(0xFF38BDF8)))
            }

            Button(
                onClick = onGenerate,
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = StudioSurfaceHigh
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(if (!isGenerating) accentBrush else Brush.horizontalGradient(listOf(StudioSurfaceHigh, StudioSurfaceHigh)), RoundedCornerShape(18.dp))
                    .testTag("generate_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = AmberGold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Generate",
                            tint = AmberOnPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = when {
                            isGenerating -> if (isHi) "बना रहा है..." else "Generating..."
                            uiState.mediaMode == MediaMode.PHOTO -> if (isHi) "फ़ोटो बनाएँ" else "Generate Photo"
                            else -> if (isHi) "वीडियो बनाएँ" else "Generate Video"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isGenerating) TextPrimary else AmberOnPrimary
                    )
                }
            }
        }

        // 6. Active Output / Loading / Transparent Error Canvas
        item {
            when (val status = uiState.generationStatus) {
                is GenerationStatus.Loading -> {
                    ShimmerGenerationCanvas(
                        stepLabel = status.stepLabel,
                        aspectRatioValue = uiState.selectedAspect.ratio
                    )
                }
                is GenerationStatus.Success -> {
                    val created = status.creation
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (created.mode == MediaMode.VIDEO.name) {
                                MotionReelPreview(
                                    creation = created,
                                    aspectRatioValue = uiState.selectedAspect.ratio.coerceIn(0.75f, 1.85f)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(uiState.selectedAspect.ratio.coerceIn(0.75f, 1.85f))
                                        .clip(RoundedCornerShape(16.dp))
                                ) {
                                    CreationMediaImage(
                                        creation = created,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        StatusBadgePill(
                                            label = if (created.isOfflineRender) "OFFLINE" else created.modelName,
                                            tint = if (created.isOfflineRender) StatusOfflineViolet else StatusOnlineGreen,
                                            background = ObsidianBg.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = created.prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${created.modelName} • ${created.aspectLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onFavoriteCreation(created) }) {
                                    Icon(
                                        imageVector = if (created.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (created.isFavorite) Color(0xFFFB7185) else TextSecondary
                                    )
                                }
                                IconButton(onClick = { onSaveCreation(created) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Save to Photos",
                                        tint = AmberGold
                                    )
                                }
                                IconButton(onClick = { onShareCreation(created) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share",
                                        tint = StudioCyan
                                    )
                                }
                            }
                        }
                    }
                }
                is GenerationStatus.Error -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StatusErrorBg,
                        border = BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = StatusErrorRed,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = status.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (status.missingKeyProvider != null) {
                                    Button(
                                        onClick = { onJumpToProviderKey(status.missingKeyProvider) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AmberGold,
                                            contentColor = AmberOnPrimary
                                        )
                                    ) {
                                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isHi) "API Key जोड़ें" else "Add Key")
                                    }
                                }
                                if (status.suggestOffline) {
                                    OutlinedButton(
                                        onClick = onSwitchToOfflineAndGenerate,
                                        border = BorderStroke(1.dp, StatusOfflineViolet.copy(alpha = 0.7f))
                                    ) {
                                        Icon(
                                            Icons.Rounded.CloudOff,
                                            contentDescription = null,
                                            tint = StatusOfflineViolet,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (isHi) "ऑफलाइन बनाएँ" else "Use Offline",
                                            color = StatusOfflineViolet
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                GenerationStatus.Idle -> {
                    // Featured Hero Showcase Card
                    HeroBannerCard(
                        isHi = isHi,
                        onTryPrompt = { onApplyInspiration(ModelCatalog.inspirations.first()) }
                    )
                }
            }
        }

        // 7. Inspiration Showcase Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isHi) "रेडी प्रॉम्प्ट आइडियाज़" else "Curated Prompts",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily),
                    color = TextPrimary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ModelCatalog.inspirations, key = { it.id }) { insp ->
                        InspirationCard(
                            inspiration = insp,
                            isHi = isHi,
                            onClick = { onApplyInspiration(insp) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeroBannerCard(
    isHi: Boolean,
    onTryPrompt: () -> Unit
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val resId = remember {
        context.resources.getIdentifier("img_hero_studio_1798446824358", "drawable", context.packageName)
    }
    val previewPainter = if (isInspection && resId != 0) painterResource(resId) else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onTryPrompt)
    ) {
        if (resId != 0) {
            AsyncImage(
                model = resId,
                contentDescription = "Kala Studio showcase",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.88f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadgePill("NO KEY BUILT-IN", StatusOnlineGreen, ObsidianBg.copy(alpha = 0.72f))
                StatusBadgePill("OFFLINE READY", StatusOfflineViolet, ObsidianBg.copy(alpha = 0.72f))
            }
            Text(
                text = if (isHi) "फ़ोटो और वीडियो, एक स्टूडियो में" else "Cinema-grade AI in your pocket",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily),
                color = TextPrimary
            )
            Text(
                text = if (isHi) "इस सीन का प्रॉम्प्ट लोड करने के लिए टैप करें" else "Tap to load this Himalayan studio prompt",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun InspirationCard(
    inspiration: PromptInspiration,
    isHi: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val resId = remember(inspiration.drawableResName) {
        context.resources.getIdentifier(inspiration.drawableResName, "drawable", context.packageName)
    }
    val previewPainter = if (isInspection && resId != 0) painterResource(resId) else null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.width(210.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                if (resId != 0) {
                    AsyncImage(
                        model = resId,
                        contentDescription = inspiration.titleEn,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                StatusBadgePill(
                    label = if (inspiration.mode == MediaMode.VIDEO) "VIDEO" else "PHOTO",
                    tint = if (inspiration.mode == MediaMode.VIDEO) StudioCyan else AmberGold,
                    background = ObsidianBg.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = if (isHi) inspiration.titleHi else inspiration.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = inspiration.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
