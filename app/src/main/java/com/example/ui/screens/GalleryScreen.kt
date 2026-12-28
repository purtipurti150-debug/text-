package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.CreationEntity
import com.example.data.model.AppLanguage
import com.example.data.model.MediaMode
import com.example.ui.components.CreationMediaImage
import com.example.ui.components.MotionReelPreview
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberOnPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusOfflineViolet
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCoral
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class GalleryFilter(val labelEn: String, val labelHi: String) {
    ALL("All", "सभी"),
    PHOTO("Photos", "फ़ोटो"),
    VIDEO("Videos", "वीडियो"),
    FAVORITES("Favorites", "पसंदीदा"),
    OFFLINE("Offline", "ऑफलाइन")
}

@Composable
fun GalleryScreen(
    creations: List<CreationEntity>,
    language: AppLanguage,
    selectedDetail: CreationEntity?,
    onOpenDetail: (CreationEntity?) -> Unit,
    onToggleFavorite: (CreationEntity) -> Unit,
    onRemix: (CreationEntity) -> Unit,
    onSaveToPhotos: (CreationEntity) -> Unit,
    onShare: (CreationEntity) -> Unit,
    onDelete: (CreationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINDI
    var filter by remember { mutableStateOf(GalleryFilter.ALL) }

    val filtered by remember(creations, filter) {
        derivedStateOf {
            creations.filter { item ->
                when (filter) {
                    GalleryFilter.ALL -> true
                    GalleryFilter.PHOTO -> item.mode == MediaMode.PHOTO.name
                    GalleryFilter.VIDEO -> item.mode == MediaMode.VIDEO.name
                    GalleryFilter.FAVORITES -> item.isFavorite
                    GalleryFilter.OFFLINE -> item.isOfflineRender
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = if (isHi) "गैलरी और क्रिएशंस" else "Gallery",
            style = MaterialTheme.typography.displaySmall.copy(fontFamily = SpaceGroteskFamily),
            color = TextPrimary
        )
        Text(
            text = if (isHi) "${creations.size} सेव की गई रचनाएँ (ऑफलाइन उपलब्ध)" else "${creations.size} creations saved locally offline",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GalleryFilter.entries.forEach { gf ->
                val sel = filter == gf
                FilterChip(
                    selected = sel,
                    onClick = { filter = gf },
                    label = { Text(if (isHi) gf.labelHi else gf.labelEn, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = StudioSurface,
                        selectedContainerColor = AmberGold.copy(alpha = 0.2f),
                        selectedLabelColor = AmberGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = "Empty gallery",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = if (isHi) "अभी कोई क्रिएशन नहीं है" else "No creations here yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isHi) "स्टूडियो में जाकर नई फ़ोटो या वीडियो बनाएँ" else "Generate a photo or video in Studio to fill your vault",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Surface(
                        onClick = { onOpenDetail(item) },
                        shape = RoundedCornerShape(18.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, StudioBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        ) {
                            CreationMediaImage(
                                creation = item,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            if (item.mode == MediaMode.VIDEO.name) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Video",
                                    tint = StudioCyan,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(34.dp)
                                        .background(ObsidianBg.copy(alpha = 0.65f), RoundedCornerShape(50))
                                        .padding(6.dp)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadgePill(
                                    label = when {
                                        item.isOfflineRender -> "OFFLINE"
                                        item.mode == MediaMode.VIDEO.name -> "VIDEO"
                                        else -> "PHOTO"
                                    },
                                    tint = when {
                                        item.isOfflineRender -> StatusOfflineViolet
                                        item.mode == MediaMode.VIDEO.name -> StudioCyan
                                        else -> AmberGold
                                    },
                                    background = ObsidianBg.copy(alpha = 0.72f)
                                )
                                if (item.isFavorite) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = "Favorite",
                                        tint = StudioCoral,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = item.prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.modelName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedDetail != null) {
        CreationDetailDialog(
            creation = selectedDetail,
            isHi = isHi,
            onDismiss = { onOpenDetail(null) },
            onToggleFavorite = { onToggleFavorite(selectedDetail) },
            onRemix = { onRemix(selectedDetail) },
            onSave = { onSaveToPhotos(selectedDetail) },
            onShare = { onShare(selectedDetail) },
            onDelete = { onDelete(selectedDetail) }
        )
    }
}

@Composable
private fun CreationDetailDialog(
    creation: CreationEntity,
    isHi: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRemix: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = StudioSurface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = creation.modelName,
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily),
                            color = TextPrimary
                        )
                        Text(
                            text = "${creation.company} • ${creation.aspectLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                if (creation.mode == MediaMode.VIDEO.name) {
                    MotionReelPreview(creation = creation)
                } else {
                    CreationMediaImage(
                        creation = creation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Surface(
                    color = StudioSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = creation.prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRemix,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberGold,
                            contentColor = AmberOnPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHi) "रीमिक्स करें" else "Remix", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onSave,
                        border = BorderStroke(1.dp, StudioCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = StudioCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHi) "सेव करें" else "Save", color = StudioCyan)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (creation.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (creation.isFavorite) StudioCoral else TextSecondary
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = StudioCyan)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = StatusErrorRed)
                    }
                }
            }
        }
    }
}
