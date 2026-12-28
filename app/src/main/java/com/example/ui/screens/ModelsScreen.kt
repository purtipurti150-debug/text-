package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AiModelSpec
import com.example.data.model.AppLanguage
import com.example.data.model.EngineRoute
import com.example.data.model.MediaMode
import com.example.data.model.ModelCatalog
import com.example.data.model.ProviderId
import com.example.data.preferences.StudioSettings
import com.example.ui.components.ProviderAvatarBadge
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOnPrimary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusOfflineViolet
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class ModelFilter(val labelEn: String, val labelHi: String) {
    ALL("All", "सभी"),
    PHOTO("Photo", "फ़ोटो"),
    VIDEO("Video", "वीडियो"),
    NO_KEY("No Key", "फ्री / नो की"),
    OFFLINE("Offline", "ऑफलाइन"),
    READY("Ready", "तैयार")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelsScreen(
    selectedPhotoModelId: String,
    selectedVideoModelId: String,
    settings: StudioSettings,
    isModelKeyReady: (AiModelSpec) -> Boolean,
    onSelectModel: (AiModelSpec) -> Unit,
    onJumpToProviderKey: (ProviderId) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = settings.language == AppLanguage.HINDI
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ModelFilter.ALL) }
    var selectedCompany by remember { mutableStateOf<String?>(null) }

    val totalCount = ModelCatalog.allModels.size
    val photoCount = remember { ModelCatalog.allModels.count { it.mode == MediaMode.PHOTO } }
    val videoCount = remember { ModelCatalog.allModels.count { it.mode == MediaMode.VIDEO } }
    val companyCount = ModelCatalog.companies.size

    val filteredModels by remember(query, filter, selectedCompany, settings) {
        derivedStateOf {
            ModelCatalog.allModels.filter { model ->
                val matchesQuery = query.isBlank() ||
                    model.displayName.contains(query, ignoreCase = true) ||
                    model.company.contains(query, ignoreCase = true) ||
                    model.tagline.contains(query, ignoreCase = true) ||
                    model.tags.any { it.contains(query, ignoreCase = true) }

                val matchesFilter = when (filter) {
                    ModelFilter.ALL -> true
                    ModelFilter.PHOTO -> model.mode == MediaMode.PHOTO
                    ModelFilter.VIDEO -> model.mode == MediaMode.VIDEO
                    ModelFilter.NO_KEY -> model.isBuiltInFree
                    ModelFilter.OFFLINE -> model.supportsOffline
                    ModelFilter.READY -> isModelKeyReady(model)
                }

                val matchesCompany = selectedCompany == null || model.company == selectedCompany
                matchesQuery && matchesFilter && matchesCompany
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Stats Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isHi) "AI मॉडल लाइब्रेरी" else "AI Model Hub",
                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = SpaceGroteskFamily),
                    color = TextPrimary
                )
                Text(
                    text = if (isHi) {
                        "$totalCount मॉडल्स • $companyCount कंपनियाँ • $photoCount फ़ोटो • $videoCount वीडियो"
                    } else {
                        "$totalCount models • $companyCount companies • $photoCount photo • $videoCount video"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        if (isHi) "मॉडल या कंपनी खोजें (जैसे FLUX, Kling, Google)..."
                        else "Search $totalCount models or companies (FLUX, Kling, Veo)...",
                        color = TextMuted
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = TextSecondary)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberGold,
                    unfocusedBorderColor = StudioBorder,
                    focusedContainerColor = StudioSurface,
                    unfocusedContainerColor = StudioSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("models_search_input")
            )
        }

        // Primary Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModelFilter.entries.forEach { f ->
                    val selected = filter == f
                    FilterChip(
                        selected = selected,
                        onClick = { filter = f },
                        label = { Text(if (isHi) f.labelHi else f.labelEn, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = StudioSurface,
                            labelColor = TextSecondary,
                            selectedContainerColor = AmberGold.copy(alpha = 0.2f),
                            selectedLabelColor = AmberGold
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = StudioBorder,
                            selectedBorderColor = AmberGold.copy(alpha = 0.65f)
                        )
                    )
                }
            }
        }

        // Company Filter Chips Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCompany == null,
                    onClick = { selectedCompany = null },
                    label = { Text(if (isHi) "सभी कंपनियाँ" else "All Companies", maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioCyan.copy(alpha = 0.18f),
                        selectedLabelColor = StudioCyan
                    )
                )
                ModelCatalog.companies.forEach { company ->
                    val sel = selectedCompany == company
                    FilterChip(
                        selected = sel,
                        onClick = { selectedCompany = if (sel) null else company },
                        label = { Text(company, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = StudioSurfaceElevated,
                            selectedContainerColor = StudioCyan.copy(alpha = 0.18f),
                            selectedLabelColor = StudioCyan
                        )
                    )
                }
            }
        }

        // Results Count
        item {
            Text(
                text = if (isHi) "${filteredModels.size} मॉडल उपलब्ध" else "Showing ${filteredModels.size} of $totalCount models",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
        }

        // Model Cards List
        items(filteredModels, key = { it.id }) { model ->
            val isActive = model.id == selectedPhotoModelId || model.id == selectedVideoModelId
            val ready = isModelKeyReady(model)
            val accent = if (model.mode == MediaMode.VIDEO) StudioCyan else AmberGold

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isActive) accent.copy(alpha = 0.08f) else StudioSurfaceElevated,
                border = BorderStroke(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = if (isActive) accent.copy(alpha = 0.65f) else StudioBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("model_card_${model.id}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProviderAvatarBadge(providerId = model.providerId, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = model.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isActive) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected model",
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${model.company} • ${model.maxResolution} • ${model.avgSpeed}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        StatusBadgePill(
                            label = if (model.mode == MediaMode.VIDEO) "VIDEO" else "PHOTO",
                            tint = accent
                        )
                    }

                    Text(
                        text = model.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when {
                            model.supportsOffline -> StatusBadgePill("100% OFFLINE", StatusOfflineViolet)
                            model.isBuiltInFree -> StatusBadgePill("NO KEY NEEDED", StatusOnlineGreen)
                            ready -> StatusBadgePill("KEY CONNECTED", StatusOnlineGreen)
                            else -> StatusBadgePill("API KEY REQUIRED", StatusWarningAmber)
                        }
                        model.tags.take(3).forEach { tag ->
                            StatusBadgePill(tag.uppercase(), TextSecondary, StudioSurface)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!ready && model.providerId.requiresKey) {
                            val targetProv = if (model.route == EngineRoute.FAL_GATEWAY) {
                                ProviderId.FAL_AI
                            } else {
                                model.providerId
                            }
                            OutlinedButton(
                                onClick = { onJumpToProviderKey(targetProv) },
                                border = BorderStroke(1.dp, StatusWarningAmber.copy(alpha = 0.6f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = StatusWarningAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (isHi) "की जोड़ें" else "Add Key",
                                    color = StatusWarningAmber
                                )
                            }
                        }
                        Button(
                            onClick = { onSelectModel(model) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isActive) StudioSurface else accent,
                                contentColor = if (isActive) accent else AmberOnPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = when {
                                    isActive -> if (isHi) "स्टूडियो में खोलें" else "Open in Studio"
                                    else -> if (isHi) "इस मॉडल को चुनें" else "Use Model"
                                },
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
