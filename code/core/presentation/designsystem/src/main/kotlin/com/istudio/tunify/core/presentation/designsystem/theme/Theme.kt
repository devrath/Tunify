package com.istudio.tunify.core.presentation.designsystem.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.istudio.tunify.core.presentation.designsystem.theme.color.backgroundDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.backgroundDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.backgroundDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.backgroundLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.backgroundLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.backgroundLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.errorLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseOnSurfaceDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseOnSurfaceDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseOnSurfaceDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseOnSurfaceLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseOnSurfaceLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseOnSurfaceLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inversePrimaryDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.inversePrimaryDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inversePrimaryDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inversePrimaryLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.inversePrimaryLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inversePrimaryLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseSurfaceDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseSurfaceDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseSurfaceDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseSurfaceLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseSurfaceLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.inverseSurfaceLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onBackgroundDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onBackgroundDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onBackgroundDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onBackgroundLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onBackgroundLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onBackgroundLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onErrorLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onPrimaryLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSecondaryLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceVariantDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceVariantDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceVariantDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceVariantLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceVariantLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onSurfaceVariantLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.onTertiaryLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineVariantDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineVariantDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineVariantDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineVariantLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineVariantLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.outlineVariantLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.primaryLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.scrimDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.scrimDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.scrimDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.scrimLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.scrimLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.scrimLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.secondaryLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceBrightDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceBrightDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceBrightDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceBrightLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceBrightLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceBrightLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighestDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighestDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighestDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighestLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighestLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerHighestLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowestDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowestDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowestDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowestLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowestLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceContainerLowestLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDimDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDimDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDimDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDimLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDimLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceDimLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceVariantDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceVariantDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceVariantDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceVariantLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceVariantLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.surfaceVariantLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryContainerDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryContainerDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryContainerDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryContainerLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryContainerLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryContainerLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryDark
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryDarkHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryDarkMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryLight
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryLightHighContrast
import com.istudio.tunify.core.presentation.designsystem.theme.color.tertiaryLightMediumContrast
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.CompactDimens
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.ExpandedDimens
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.LocalTunifyDimens
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.MediumDimens
import com.istudio.tunify.core.presentation.designsystem.theme.typography.TunifyTypography

enum class ContrastLevel {
    STANDARD,
    MEDIUM,
    HIGH
}

private val lightScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

private val mediumContrastLightColorScheme = lightColorScheme(
    primary = primaryLightMediumContrast,
    onPrimary = onPrimaryLightMediumContrast,
    primaryContainer = primaryContainerLightMediumContrast,
    onPrimaryContainer = onPrimaryContainerLightMediumContrast,
    secondary = secondaryLightMediumContrast,
    onSecondary = onSecondaryLightMediumContrast,
    secondaryContainer = secondaryContainerLightMediumContrast,
    onSecondaryContainer = onSecondaryContainerLightMediumContrast,
    tertiary = tertiaryLightMediumContrast,
    onTertiary = onTertiaryLightMediumContrast,
    tertiaryContainer = tertiaryContainerLightMediumContrast,
    onTertiaryContainer = onTertiaryContainerLightMediumContrast,
    error = errorLightMediumContrast,
    onError = onErrorLightMediumContrast,
    errorContainer = errorContainerLightMediumContrast,
    onErrorContainer = onErrorContainerLightMediumContrast,
    background = backgroundLightMediumContrast,
    onBackground = onBackgroundLightMediumContrast,
    surface = surfaceLightMediumContrast,
    onSurface = onSurfaceLightMediumContrast,
    surfaceVariant = surfaceVariantLightMediumContrast,
    onSurfaceVariant = onSurfaceVariantLightMediumContrast,
    outline = outlineLightMediumContrast,
    outlineVariant = outlineVariantLightMediumContrast,
    scrim = scrimLightMediumContrast,
    inverseSurface = inverseSurfaceLightMediumContrast,
    inverseOnSurface = inverseOnSurfaceLightMediumContrast,
    inversePrimary = inversePrimaryLightMediumContrast,
    surfaceDim = surfaceDimLightMediumContrast,
    surfaceBright = surfaceBrightLightMediumContrast,
    surfaceContainerLowest = surfaceContainerLowestLightMediumContrast,
    surfaceContainerLow = surfaceContainerLowLightMediumContrast,
    surfaceContainer = surfaceContainerLightMediumContrast,
    surfaceContainerHigh = surfaceContainerHighLightMediumContrast,
    surfaceContainerHighest = surfaceContainerHighestLightMediumContrast,
)

private val highContrastLightColorScheme = lightColorScheme(
    primary = primaryLightHighContrast,
    onPrimary = onPrimaryLightHighContrast,
    primaryContainer = primaryContainerLightHighContrast,
    onPrimaryContainer = onPrimaryContainerLightHighContrast,
    secondary = secondaryLightHighContrast,
    onSecondary = onSecondaryLightHighContrast,
    secondaryContainer = secondaryContainerLightHighContrast,
    onSecondaryContainer = onSecondaryContainerLightHighContrast,
    tertiary = tertiaryLightHighContrast,
    onTertiary = onTertiaryLightHighContrast,
    tertiaryContainer = tertiaryContainerLightHighContrast,
    onTertiaryContainer = onTertiaryContainerLightHighContrast,
    error = errorLightHighContrast,
    onError = onErrorLightHighContrast,
    errorContainer = errorContainerLightHighContrast,
    onErrorContainer = onErrorContainerLightHighContrast,
    background = backgroundLightHighContrast,
    onBackground = onBackgroundLightHighContrast,
    surface = surfaceLightHighContrast,
    onSurface = onSurfaceLightHighContrast,
    surfaceVariant = surfaceVariantLightHighContrast,
    onSurfaceVariant = onSurfaceVariantLightHighContrast,
    outline = outlineLightHighContrast,
    outlineVariant = outlineVariantLightHighContrast,
    scrim = scrimLightHighContrast,
    inverseSurface = inverseSurfaceLightHighContrast,
    inverseOnSurface = inverseOnSurfaceLightHighContrast,
    inversePrimary = inversePrimaryLightHighContrast,
    surfaceDim = surfaceDimLightHighContrast,
    surfaceBright = surfaceBrightLightHighContrast,
    surfaceContainerLowest = surfaceContainerLowestLightHighContrast,
    surfaceContainerLow = surfaceContainerLowLightHighContrast,
    surfaceContainer = surfaceContainerLightHighContrast,
    surfaceContainerHigh = surfaceContainerHighLightHighContrast,
    surfaceContainerHighest = surfaceContainerHighestLightHighContrast,
)

private val mediumContrastDarkColorScheme = darkColorScheme(
    primary = primaryDarkMediumContrast,
    onPrimary = onPrimaryDarkMediumContrast,
    primaryContainer = primaryContainerDarkMediumContrast,
    onPrimaryContainer = onPrimaryContainerDarkMediumContrast,
    secondary = secondaryDarkMediumContrast,
    onSecondary = onSecondaryDarkMediumContrast,
    secondaryContainer = secondaryContainerDarkMediumContrast,
    onSecondaryContainer = onSecondaryContainerDarkMediumContrast,
    tertiary = tertiaryDarkMediumContrast,
    onTertiary = onTertiaryDarkMediumContrast,
    tertiaryContainer = tertiaryContainerDarkMediumContrast,
    onTertiaryContainer = onTertiaryContainerDarkMediumContrast,
    error = errorDarkMediumContrast,
    onError = onErrorDarkMediumContrast,
    errorContainer = errorContainerDarkMediumContrast,
    onErrorContainer = onErrorContainerDarkMediumContrast,
    background = backgroundDarkMediumContrast,
    onBackground = onBackgroundDarkMediumContrast,
    surface = surfaceDarkMediumContrast,
    onSurface = onSurfaceDarkMediumContrast,
    surfaceVariant = surfaceVariantDarkMediumContrast,
    onSurfaceVariant = onSurfaceVariantDarkMediumContrast,
    outline = outlineDarkMediumContrast,
    outlineVariant = outlineVariantDarkMediumContrast,
    scrim = scrimDarkMediumContrast,
    inverseSurface = inverseSurfaceDarkMediumContrast,
    inverseOnSurface = inverseOnSurfaceDarkMediumContrast,
    inversePrimary = inversePrimaryDarkMediumContrast,
    surfaceDim = surfaceDimDarkMediumContrast,
    surfaceBright = surfaceBrightDarkMediumContrast,
    surfaceContainerLowest = surfaceContainerLowestDarkMediumContrast,
    surfaceContainerLow = surfaceContainerLowDarkMediumContrast,
    surfaceContainer = surfaceContainerDarkMediumContrast,
    surfaceContainerHigh = surfaceContainerHighDarkMediumContrast,
    surfaceContainerHighest = surfaceContainerHighestDarkMediumContrast,
)

private val highContrastDarkColorScheme = darkColorScheme(
    primary = primaryDarkHighContrast,
    onPrimary = onPrimaryDarkHighContrast,
    primaryContainer = primaryContainerDarkHighContrast,
    onPrimaryContainer = onPrimaryContainerDarkHighContrast,
    secondary = secondaryDarkHighContrast,
    onSecondary = onSecondaryDarkHighContrast,
    secondaryContainer = secondaryContainerDarkHighContrast,
    onSecondaryContainer = onSecondaryContainerDarkHighContrast,
    tertiary = tertiaryDarkHighContrast,
    onTertiary = onTertiaryDarkHighContrast,
    tertiaryContainer = tertiaryContainerDarkHighContrast,
    onTertiaryContainer = onTertiaryContainerDarkHighContrast,
    error = errorDarkHighContrast,
    onError = onErrorDarkHighContrast,
    errorContainer = errorContainerDarkHighContrast,
    onErrorContainer = onErrorContainerDarkHighContrast,
    background = backgroundDarkHighContrast,
    onBackground = onBackgroundDarkHighContrast,
    surface = surfaceDarkHighContrast,
    onSurface = onSurfaceDarkHighContrast,
    surfaceVariant = surfaceVariantDarkHighContrast,
    onSurfaceVariant = onSurfaceVariantDarkHighContrast,
    outline = outlineDarkHighContrast,
    outlineVariant = outlineVariantDarkHighContrast,
    scrim = scrimDarkHighContrast,
    inverseSurface = inverseSurfaceDarkHighContrast,
    inverseOnSurface = inverseOnSurfaceDarkHighContrast,
    inversePrimary = inversePrimaryDarkHighContrast,
    surfaceDim = surfaceDimDarkHighContrast,
    surfaceBright = surfaceBrightDarkHighContrast,
    surfaceContainerLowest = surfaceContainerLowestDarkHighContrast,
    surfaceContainerLow = surfaceContainerLowDarkHighContrast,
    surfaceContainer = surfaceContainerDarkHighContrast,
    surfaceContainerHigh = surfaceContainerHighDarkHighContrast,
    surfaceContainerHighest = surfaceContainerHighestDarkHighContrast,
)

@Composable
fun MaterialAppTheme(
    // Flag to determine the dark/light theme
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Window Size class to determine the screen size
    windowClassSize: WindowSizeClass? = loadLocalWindowSizeClass(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    contrastLevel: ContrastLevel = ContrastLevel.STANDARD,
    // Parent most top level composable
    content: @Composable () -> Unit
) {
    // We need context here because the support for dynamic colors comes from android system
    val context = LocalContext.current
    val view = LocalView.current

    val dimens = when (windowClassSize?.widthSizeClass) {
        WindowWidthSizeClass.Compact -> CompactDimens
        WindowWidthSizeClass.Medium -> MediumDimens
        WindowWidthSizeClass.Expanded -> ExpandedDimens
        else -> MediumDimens
    }


    // We can apply one of four different color scheme's depending on what type of device the user has.
    // CONDITION-1:-> If the user is running on android-12 and above, We need to use dynamic colors.
    // CONDITION-2:-> If the user is running on device prior to android-12, We will use normal material-2 theme.
    // CONDITION-3:-> If the user again is using light theme, then we use light colors else use dark colors.
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            // CONDITION-1:-> If the user is running on android-12 and above, We need to use dynamic colors.
            if (darkTheme){
                // CONDITION-3:-> If the user again is using dark theme, then we use dark colors.
                dynamicDarkColorScheme(context)
            } else {
                // CONDITION-3:-> If the user again is using light theme, then we use light colors.
                dynamicLightColorScheme(context)
            }
        }
        darkTheme -> {
            // CONDITION-1:-> If the user is running on below android-12, We need to use material-2 colors.
            // CONDITION-3:-> If the user again is using dark theme, then we use dark colors.
            when (contrastLevel) {
                ContrastLevel.STANDARD -> darkScheme
                ContrastLevel.MEDIUM -> mediumContrastDarkColorScheme
                ContrastLevel.HIGH -> highContrastDarkColorScheme
            }
        }
        else -> {
            // CONDITION-1:-> If the user is running on below android-12, We need to use material-2 colors.
            // CONDITION-3:-> If the user again is using light theme, then we use light colors.
            when (contrastLevel) {
                ContrastLevel.STANDARD -> lightScheme
                ContrastLevel.MEDIUM -> mediumContrastLightColorScheme
                ContrastLevel.HIGH -> highContrastLightColorScheme
            }
        }
    }

    // Set the color for the status bar
    if (!view.isInEditMode) {
        /* getting the current window by tapping into the Activity */
        val currentWindow = (view.context as? Activity)?.window
            ?: throw Exception("Not in an activity - unable to get Window reference")

        SideEffect {
            /* the default code did the same cast here - might as well use our new variable! */
            currentWindow.statusBarColor = colorScheme.primary.toArgb()
            /* accessing the insets controller to change appearance of the status bar, with 100% less deprecation warnings */
            WindowCompat.getInsetsController(currentWindow, view).isAppearanceLightStatusBars =
                darkTheme
        }
    }

    CompositionLocalProvider(LocalTunifyDimens provides dimens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TunifyTypography,
            content = content
        )
    }
}

/** *************************** Window Size Helper Classes *************************** **/
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun loadLocalWindowSizeClass(): WindowSizeClass? {
    return LocalContext.current.findActivity()?.let { activity ->
        calculateWindowSizeClass(activity)
    }
}

private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}
/** *************************** Window Size Helper Classes *************************** **/