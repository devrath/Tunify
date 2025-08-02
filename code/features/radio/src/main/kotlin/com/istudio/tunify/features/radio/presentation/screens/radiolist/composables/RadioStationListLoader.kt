package com.istudio.tunify.features.radio.presentation.screens.radiolist.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.istudio.tunify.core.presentation.designsystem.theme.previews.ThemePreviews

@Composable
fun RadioStationListLoader(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@ThemePreviews
@Composable
fun RadioStationListLoaderPreview() {
    MaterialTheme {
        RadioStationListLoader()
    }
}