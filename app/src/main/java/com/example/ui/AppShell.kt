package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppLanguage
import com.example.data.model.ModelCatalog
import com.example.data.model.MediaMode
import com.example.ui.screens.ApiKeysScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.ModelsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class NavDestination(
    val tab: AppTab,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val destinations = listOf(
    NavDestination(AppTab.STUDIO, "Studio", "स्टूडियो", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestination(AppTab.MODELS, "Models", "मॉडल्स", Icons.Rounded.GridView, Icons.Outlined.GridView),
    NavDestination(AppTab.GALLERY, "Gallery", "गैलरी", Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    NavDestination(AppTab.KEYS, "API Keys", "API की", Icons.Rounded.Key, Icons.Outlined.Key)
)

@Composable
fun AppShell(
    viewModel: StudioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isConnected by viewModel.isNetworkConnected.collectAsStateWithLifecycle()
    val creations by viewModel.creations.collectAsStateWithLifecycle()
    val isHi = settings.language == AppLanguage.HINDI
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Secondary tabs navigate cleanly back to Studio on system Back
    if (uiState.activeTab != AppTab.STUDIO) {
        BackHandler { viewModel.selectTab(AppTab.STUDIO) }
    }

    val activeModel = ModelCatalog.findById(
        if (uiState.mediaMode == MediaMode.PHOTO) uiState.selectedPhotoModelId else uiState.selectedVideoModelId
    )
    val activeKeyReady = viewModel.isModelKeyReady(activeModel, settings)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianBg, StudioSurface.copy(alpha = 0.45f), ObsidianBg)
                )
            )
    ) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = StudioSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isHi) dest.labelHi else dest.labelEn,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AmberGold,
                                    selectedTextColor = AmberGold,
                                    indicatorColor = AmberGoldDark,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = StudioSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isHi) dest.labelHi else dest.labelEn,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AmberGold,
                                    selectedTextColor = AmberGold,
                                    indicatorColor = AmberGoldDark,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)

                    when (uiState.activeTab) {
                        AppTab.STUDIO -> StudioScreen(
                            uiState = uiState,
                            settings = settings,
                            isNetworkConnected = isConnected,
                            isModelKeyReady = activeKeyReady,
                            onSetMediaMode = viewModel::setMediaMode,
                            onPromptChange = viewModel::updatePrompt,
                            onNegativePromptChange = viewModel::updateNegativePrompt,
                            onEnhancePrompt = viewModel::enhancePromptWithAi,
                            onSelectStyle = viewModel::selectStyle,
                            onSelectAspect = viewModel::selectAspect,
                            onSelectResolution = viewModel::selectResolution,
                            onSelectDuration = viewModel::selectDuration,
                            onSelectCameraMotion = viewModel::selectCameraMotion,
                            onOpenModelsPicker = { viewModel.selectTab(AppTab.MODELS) },
                            onToggleOffline = viewModel::toggleOfflineMode,
                            onGenerate = viewModel::generate,
                            onSwitchToOfflineAndGenerate = viewModel::switchToOfflineAndGenerate,
                            onJumpToProviderKey = viewModel::jumpToProviderKey,
                            onApplyInspiration = viewModel::applyInspiration,
                            onFavoriteCreation = viewModel::toggleFavorite,
                            onSaveCreation = viewModel::exportToPhotos,
                            onShareCreation = viewModel::shareCreation,
                            modifier = contentModifier
                        )

                        AppTab.MODELS -> ModelsScreen(
                            selectedPhotoModelId = uiState.selectedPhotoModelId,
                            selectedVideoModelId = uiState.selectedVideoModelId,
                            settings = settings,
                            isModelKeyReady = { viewModel.isModelKeyReady(it, settings) },
                            onSelectModel = { viewModel.selectModel(it, jumpToStudio = true) },
                            onJumpToProviderKey = viewModel::jumpToProviderKey,
                            modifier = contentModifier
                        )

                        AppTab.GALLERY -> GalleryScreen(
                            creations = creations,
                            language = settings.language,
                            selectedDetail = uiState.selectedCreationForDetail,
                            onOpenDetail = viewModel::openCreationDetail,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onRemix = viewModel::remixCreation,
                            onSaveToPhotos = viewModel::exportToPhotos,
                            onShare = viewModel::shareCreation,
                            onDelete = viewModel::deleteCreation,
                            modifier = contentModifier
                        )

                        AppTab.KEYS -> ApiKeysScreen(
                            settings = settings,
                            isNetworkConnected = isConnected,
                            focusedProvider = uiState.focusedProviderForKeyEntry,
                            onToggleOffline = viewModel::toggleOfflineMode,
                            onSelectLanguage = viewModel::setLanguage,
                            onSaveApiKey = viewModel::saveApiKey,
                            onSaveCustomUrl = viewModel::saveCustomBaseUrl,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }
}
