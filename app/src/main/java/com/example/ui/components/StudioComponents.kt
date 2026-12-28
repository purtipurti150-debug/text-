package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.db.CreationEntity
import com.example.data.model.CameraMotion
import com.example.data.model.ProviderId
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ProviderAvatarBadge(
    providerId: ProviderId,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val accent = providerId.accentColor
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.08f))
                )
            )
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = providerId.shortBadge,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
    }
}

@Composable
fun StatusBadgePill(
    label: String,
    tint: Color,
    background: Color = tint.copy(alpha = 0.14f),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = background,
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CreationMediaImage(
    creation: CreationEntity,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current

    val model: Any? = remember(creation.localImagePath, creation.drawableResName) {
        when {
            creation.localImagePath.isNotBlank() && File(creation.localImagePath).exists() ->
                File(creation.localImagePath)
            creation.drawableResName.isNotBlank() -> {
                val resId = context.resources.getIdentifier(
                    creation.drawableResName, "drawable", context.packageName
                )
                if (resId != 0) resId else null
            }
            else -> null
        }
    }

    val previewPainter = if (isInspection && model is Int) painterResource(model) else null

    if (model != null) {
        AsyncImage(
            model = model,
            contentDescription = creation.prompt.take(60),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(StudioSurfaceElevated, ObsidianBg))
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Videocam,
                contentDescription = "Media preview",
                tint = StudioCyan,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

/**
 * Animated Video Motion Reel Player supporting real Ken Burns camera physics,
 * light-leak particle shimmer, Play/Pause, and timeline scrubbing.
 */
@Composable
fun MotionReelPreview(
    creation: CreationEntity,
    modifier: Modifier = Modifier,
    aspectRatioValue: Float = 16f / 9f
) {
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) }
    val durationSec = creation.durationSec.coerceIn(3, 15)
    val motion = CameraMotion.entries.firstOrNull { it.id == creation.cameraMotionId } ?: CameraMotion.ZOOM_IN

    LaunchedEffect(isPlaying, durationSec) {
        while (isPlaying) {
            delay(33L)
            progress = (progress + 0.033f / durationSec).let { if (it > 1f) 0f else it }
        }
    }

    val scale: Float
    val tx: Float
    val ty: Float
    when (motion) {
        CameraMotion.ZOOM_IN -> {
            scale = 1.0f + progress * 0.24f
            tx = 0f
            ty = -progress * 14f
        }
        CameraMotion.ZOOM_OUT -> {
            scale = 1.24f - progress * 0.24f
            tx = 0f
            ty = progress * 10f
        }
        CameraMotion.PAN_RIGHT -> {
            scale = 1.22f
            tx = (-45f + progress * 90f)
            ty = 0f
        }
        CameraMotion.ORBIT -> {
            scale = 1.20f
            tx = cos(progress * 6.283f) * 28f
            ty = sin(progress * 6.283f) * 16f
        }
        CameraMotion.TILT_UP -> {
            scale = 1.22f
            tx = 0f
            ty = 34f - progress * 68f
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatioValue)
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianBg)
                .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
        ) {
            CreationMediaImage(
                creation = creation,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = tx
                        translationY = ty
                    }
            )

            // Subtle moving light leak overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val beamX = size.width * (0.15f + progress * 0.7f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmberGold.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(beamX, size.height * 0.28f),
                        radius = size.width * 0.42f
                    ),
                    radius = size.width * 0.42f,
                    center = Offset(beamX, size.height * 0.28f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StudioCyan.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width - beamX, size.height * 0.75f),
                        radius = size.width * 0.36f
                    ),
                    radius = size.width * 0.36f,
                    center = Offset(size.width - beamX, size.height * 0.75f)
                )
            }

            // Top badge strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadgePill(
                    label = if (creation.isOfflineRender) "OFFLINE REEL" else "VIDEO • ${motion.labelEn.uppercase()}",
                    tint = StudioCyan,
                    background = ObsidianBg.copy(alpha = 0.72f)
                )
                val elapsed = progress * durationSec
                StatusBadgePill(
                    label = String.format(Locale.US, "00:%04.1f / 00:%02d.0", elapsed, durationSec),
                    tint = TextPrimary,
                    background = ObsidianBg.copy(alpha = 0.72f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(StudioSurfaceElevated)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause preview" else "Play preview",
                    tint = AmberGold,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Slider(
                value = progress,
                onValueChange = {
                    isPlaying = false
                    progress = it
                },
                colors = SliderDefaults.colors(
                    thumbColor = AmberGold,
                    activeTrackColor = StudioCyan,
                    inactiveTrackColor = StudioBorder
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ShimmerGenerationCanvas(
    stepLabel: String,
    aspectRatioValue: Float,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "gen_shimmer")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatioValue.coerceIn(0.65f, 1.9f))
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, AmberGold.copy(alpha = 0.35f * pulse), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(color = ObsidianBg)
            val cx = w * (0.2f + 0.6f * sin(phase * 6.283f).let { (it + 1f) / 2f })
            val cy = h * (0.25f + 0.5f * cos(phase * 6.283f).let { (it + 1f) / 2f })
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AmberGold.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(StudioCyan.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w - cx, h - cy),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w - cx, h - cy)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AmberGold.copy(alpha = 0.16f * pulse))
                    .border(1.dp, AmberGold.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Generating",
                    tint = AmberGold,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Crafting pixels & lighting...",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
