package com.istudio.tunify.features.radio.presentation.screens.radiolist.composables

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumCountryTopAppBar(
    country: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)

    // Gentle shimmer & breathing halo
    val anim = rememberInfiniteTransition(label = "countryAppBar")
    val phase by anim.animateFloat(
        initialValue = 0f,
        targetValue = 480f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing)),
        label = "phase"
    )
    val breath by anim.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing)),
        label = "breath"
    )

    val prism = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            secondary,
            tertiary,
            MaterialTheme.colorScheme.primary
        ),
        start = Offset(-phase, 0f),
        end = Offset(300f - phase, 0f),
        tileMode = TileMode.Mirror
    )

    CenterAlignedTopAppBar(
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Soft halo behind the emblem
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(40.dp)) {
                        val r = size.minDimension / 2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(secondary.copy(alpha = 0.20f), Color.Transparent)
                            ),
                            radius = r * breath,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }
                    // Glassy emblem capsule with animated border
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                CircleShape
                            )
                            .border(1.dp, outline, CircleShape)
                            .padding(2.dp)
                            .background(prism, CircleShape)
                            .padding(2.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShareLocation,
                            contentDescription = "Countries",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Text(
                    text = country.replaceFirstChar { it.uppercaseChar() },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = { actions() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumLanguageTopAppBar(
    language: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)

    // Gentle shimmer + breathing halo
    val anim = rememberInfiniteTransition(label = "languageAppBar")
    val phase by anim.animateFloat(
        initialValue = 0f,
        targetValue = 480f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing)),
        label = "phase"
    )
    val breath by anim.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing)),
        label = "breath"
    )

    val prism = Brush.linearGradient(
        colors = listOf(primary, secondary, tertiary, primary),
        start = Offset(-phase, 0f),
        end = Offset(300f - phase, 0f),
        tileMode = TileMode.Mirror
    )

    CenterAlignedTopAppBar(
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Soft halo behind emblem
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(40.dp)) {
                        val r = size.minDimension / 2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(secondary.copy(alpha = 0.20f), Color.Transparent)
                            ),
                            radius = r * breath,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }
                    // Glass capsule with animated border
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                CircleShape
                            )
                            .border(1.dp, outline, CircleShape)
                            .padding(2.dp)
                            .background(prism, CircleShape)
                            .padding(2.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Language",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Text(
                    text = language.replaceFirstChar { it.uppercaseChar() },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = { actions() }
    )
}
