package com.istudio.tunify.features.radio.presentation.screens.radiolist.composables

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.presentation.designsystem.theme.previews.ThemePreviews
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.screens.player.composables.FavoriteHeartButton

/* ────────────────────────────── Public Empty States ────────────────────────────── */

@Composable
fun NoCountries(modifier: Modifier) {
    EmptyStateCard(
        title = stringResource(id = R.string.str_no_countries),
        icon = {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(30.dp)
            )
        },
        modifier = modifier
    )
}

@Composable
fun NoFavouriteStations(
    modifier: Modifier = Modifier
) {
    EmptyStateCard(
        title = stringResource(id = R.string.str_no_favourites),
        icon = {
            // Make the heart feel tappable even in empty state (decorative)
            FavoriteHeartButton(
                selected = true,
                onToggle = {},
                modifier = Modifier.size(60.dp)
            )
        },
        modifier = modifier
    )
}

@Composable
fun NoLanguages(modifier: Modifier) {
    EmptyStateCard(
        title = stringResource(id = R.string.str_no_languages),
        icon = {
            Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(30.dp)
            )
        },
        modifier = modifier
    )
}

@Composable
fun NoStations(modifier: Modifier) {
    EmptyStateCard(
        title = stringResource(id = R.string.str_no_stations),
        icon = {
            Icon(
                imageVector = Icons.Filled.Radio,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(30.dp)
            )
        },
        modifier = modifier
    )
}

/* ────────────────────────────── Premium Empty Card ────────────────────────────── */

@Composable
private fun EmptyStateCard(
    title: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    // Subtle motion: breathing halo + drifting prism on the icon capsule
    val infinite = rememberInfiniteTransition(label = "emptyState")
    val breath by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 480f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing)),
        label = "phase"
    )

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .padding(horizontal = 24.dp)
    ) {
        // Soft aurora halo behind the emblem
        Box(
            modifier = Modifier
                .size(160.dp)
                .padding(bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val r = size.minDimension / 2f
                drawIntoCanvas {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                secondary.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        ),
                        radius = r * breath,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
            }

            // Glassy emblem capsule with animated prism
            val capsuleBrush = Brush.linearGradient(
                colors = listOf(
                    secondary,
                    tertiary,
                    secondary
                ),
                start = Offset(-phase, 0f),
                end = Offset(300f - phase, 0f),
                tileMode = TileMode.Mirror
            )

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                            )
                        ),
                        CircleShape
                    )
                    .border(1.dp, outline, CircleShape)
                    .padding(6.dp)
                    .background(capsuleBrush, CircleShape)
                    .padding(6.dp)
                    .background(surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

/* ────────────────────────────── Previews ────────────────────────────── */

@ThemePreviews
@Composable
private fun PreviewNoCountries() {
    MaterialTheme { NoCountries(Modifier) }
}

@ThemePreviews
@Composable
private fun PreviewNoFavourites() {
    MaterialTheme { NoFavouriteStations() }
}

@ThemePreviews
@Composable
private fun PreviewNoLanguages() {
    MaterialTheme { NoLanguages(Modifier) }
}

@ThemePreviews
@Composable
private fun PreviewNoStations() {
    MaterialTheme { NoStations(Modifier) }
}
