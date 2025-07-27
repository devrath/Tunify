package com.istudio.tunify.features.radio.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.istudio.tunify.core.model.RadioStation
import kotlinx.serialization.Serializable

sealed class Screen : NavKey{
    @Serializable
    data object RadioList : Screen()
    @Serializable
    data class RadioPlayer(val radioStation: RadioStation) : Screen()
}