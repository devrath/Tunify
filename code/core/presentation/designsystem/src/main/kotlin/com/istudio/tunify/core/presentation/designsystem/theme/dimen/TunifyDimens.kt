package com.istudio.tunify.core.presentation.designsystem.theme.dimen

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class TunifyDimens(
    val spacing4: Dp = 4.dp,
    val spacing8: Dp = 8.dp,
    val spacing16: Dp = 16.dp,
    val spacing24: Dp = 24.dp,
    val spacing32: Dp = 32.dp,
    val spacing40: Dp = 40.dp,
    val cornerRadius: Dp = 8.dp,
    val iconSize: Dp = 24.dp
)

val CompactDimens = TunifyDimens(
    spacing4 = 2.dp,
    spacing8 = 4.dp,
    spacing16 = 8.dp,
    spacing24 = 12.dp,
    spacing32 = 16.dp,
    spacing40 = 24.dp,
    cornerRadius = 6.dp,
    iconSize = 20.dp
)

val MediumDimens = TunifyDimens(
    spacing4 = 4.dp,
    spacing8 = 8.dp,
    spacing16 = 16.dp,
    spacing24 = 24.dp,
    spacing32 = 32.dp,
    spacing40 = 40.dp,
    cornerRadius = 8.dp,
    iconSize = 24.dp
)

val ExpandedDimens = TunifyDimens(
    spacing4 = 6.dp,
    spacing8 = 12.dp,
    spacing16 = 24.dp,
    spacing24 = 32.dp,
    spacing32 = 40.dp,
    spacing40 = 56.dp,
    cornerRadius = 12.dp,
    iconSize = 32.dp
)