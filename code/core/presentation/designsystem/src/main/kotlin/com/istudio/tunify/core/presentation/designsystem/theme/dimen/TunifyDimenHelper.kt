package com.istudio.tunify.core.presentation.designsystem.theme.dimen

import androidx.compose.runtime.Composable

object TunifyDimenHelper {
    val current: TunifyDimens
        @Composable get() = LocalTunifyDimens.current
}