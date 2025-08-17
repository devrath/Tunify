package com.istudio.tunify.appupdate.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.istudio.tunify.appupdate.publicaccess.AppUpdateUiState
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.ThemePreviews

@Composable
fun UpdateBanner(
    ui: AppUpdateUiState,
    onCompleteFlexible: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressPercent = ui.flexibleProgressPercent
    val ready = ui.flexibleDownloadedReady

    if (progressPercent == null && !ready) return

    // Shimmer phase for border/progress
    val shimmer = rememberInfiniteTransition(label = "updateBannerShimmer")
    val phase by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 4200, easing = FastOutSlowInEasing)
        ),
        label = "phase"
    )

    val shape = RoundedCornerShape(18.dp)
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)

    // Animated prism border (full strength)
    val prism = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.primary
        ),
        start = Offset(-phase, 0f),
        end = Offset(300f - phase, 0f),
        tileMode = TileMode.Mirror
    )

    // Alpha-applied border for outer ring
    val prismRing = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        ),
        start = Offset(-phase, 0f),
        end = Offset(300f - phase, 0f),
        tileMode = TileMode.Mirror
    )

    Surface(
        tonalElevation = TunifyDimen.current.dimen3,
        shape = shape,
        modifier = modifier
            .padding(
                horizontal = TunifyDimen.current.dimen16,
                vertical = TunifyDimen.current.dimen12
            )
            .clip(shape)
            .background(
                // soft glass base
                MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                shape
            ),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .background(prismRing, shape) // ← outer shimmering ring
                .padding(1.dp)
                .background(outline.copy(alpha = 0.35f), shape) // subtle inner outline
                .padding(1.dp)
                .background(MaterialTheme.colorScheme.surface, shape)
                .padding(TunifyDimen.current.dimen12)
        ) {
            AnimatedContent(
                targetState = ready,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "updateState"
            ) { isReady ->
                if (!isReady) {
                    // DOWNLOADING
                    val animatedProgress by animateFloatAsState(
                        targetValue = (progressPercent ?: 0).coerceIn(0, 100) / 100f,
                        animationSpec = tween(450, easing = FastOutSlowInEasing),
                        label = "progressAnim"
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen10)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Downloading update… ${(progressPercent ?: 0)}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        PremiumLinearProgress(
                            progress = animatedProgress,
                            activeBrush = prism,       // ← use full-strength prism INSIDE the bar
                            phase = phase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        Text(
                            text = "You can keep listening while we prepare the update.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    // READY TO RESTART
                    Column(
                        verticalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen10)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "Update downloaded. Restart to finish.",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen8),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(onClick = onCompleteFlexible) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Filled.Update,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Restart now")
                            }
                            TextButton(onClick = { /* optional: snooze */ }) {
                                Text("Later")
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ───────────────────────── Premium progress with shimmer + spark ───────────────────────── */

@Composable
private fun PremiumLinearProgress(
    progress: Float,          // 0f..1f
    activeBrush: Brush,       // shimmering fill (we pass `prism`)
    phase: Float,             // for sheen angle / future tweaks
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    val endSparkColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)

    androidx.compose.foundation.Canvas(modifier = modifier) {
        val radius = size.height / 2f

        // Base track
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(radius, radius)
        )

        // Active fill with shimmering brush
        val activeW = (size.width * progress.coerceIn(0f, 1f))
        if (activeW > 0f) {
            drawRoundRect(
                brush = activeBrush,
                size = Size(activeW, size.height),
                cornerRadius = CornerRadius(radius, radius)
            )

            // Spark at the end of the bar
            val cx = activeW
            val cy = size.height / 2f
            drawIntoCanvas {
                drawCircle(
                    color = endSparkColor,
                    radius = radius * 0.85f,
                    center = Offset(cx, cy),
                    blendMode = BlendMode.Plus
                )
            }

            // Top sheen
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.Transparent
                    )
                ),
                size = Size(activeW, size.height / 2.6f),
                cornerRadius = CornerRadius(radius, radius),
                blendMode = BlendMode.Softlight
            )
        }
    }
}

/* ───────────────────────── Previews ─────────────────────────
 * If your AppUpdateUiState has a different constructor,
 * just adjust the preview instances accordingly.
 */

@ThemePreviews
@Composable
private fun UpdateBannerPreview_Downloading() {
    // Example: progress 56%, not ready
    val ui = AppUpdateUiState(
        flexibleProgressPercent = 56,
        flexibleDownloadedReady = false
    )
    UpdateBanner(
        ui = ui,
        onCompleteFlexible = {}
    )
}

@ThemePreviews
@Composable
private fun UpdateBannerPreview_Ready() {
    // Example: ready to restart
    val ui = AppUpdateUiState(
        flexibleProgressPercent = null,
        flexibleDownloadedReady = true
    )
    UpdateBanner(
        ui = ui,
        onCompleteFlexible = {}
    )
}
