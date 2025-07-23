package com.istudio.tunify.core.presentation.designsystem.theme.dimen

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * USAGES
 * Modifier.padding(TunifyDimenHelper.current[16])
 */

@Immutable
data class TunifyDimens(
    val none: Dp = 0.dp,
    val spacing: Map<Int, Dp>
) {
    operator fun get(index: Int): Dp = spacing.getOrDefault(index, 0.dp)
}

val CompactDimens = generateDimens(scale = 0.875f)
val MediumDimens = generateDimens(scale = 1.0f)
val ExpandedDimens = generateDimens(scale = 1.33f)

// Helper function to generate the spacing map
private fun generateDimens(scale: Float): TunifyDimens {
    val spacingMap = (1..50).associateWith { (it * scale).dp }
    return TunifyDimens(
        none = 0.dp,
        spacing = spacingMap
    )
}

