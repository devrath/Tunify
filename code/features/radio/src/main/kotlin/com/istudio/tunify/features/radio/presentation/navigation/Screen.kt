package com.istudio.tunify.features.radio.presentation.navigation

import com.istudio.tunify.core.model.RadioStation

sealed class Screen {
    data object RadioList : Screen()
    data class RadioPlayer(val radioStation: RadioStation) : Screen()
}