package com.istudio.tunify.core.presentation.designsystem.theme.dimen

import androidx.compose.runtime.Composable

object TunifyDimen {
    val current: TunifyDimens
        @Composable get() = LocalTunifyDimens.current
}