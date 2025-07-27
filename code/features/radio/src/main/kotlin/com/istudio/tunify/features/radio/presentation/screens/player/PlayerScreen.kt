@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.istudio.tunify.core.model.RadioStation

@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    radioStation: RadioStation
) {

    //val viewModel: PlayerViewModel = hiltViewModel()

    Column(
        modifier = modifier.fillMaxSize().background(color = Color.Cyan)
    ) {
        // You can now access viewModel.radioStation
        //Log.d("DEVRATH",viewModel.radioStation.name)
    }
}