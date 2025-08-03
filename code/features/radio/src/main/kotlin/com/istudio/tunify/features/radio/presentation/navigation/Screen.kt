package com.istudio.tunify.features.radio.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.model.RadioStation
import kotlinx.serialization.Serializable

sealed class Screen : NavKey{
    @Serializable
    data object RadioList : Screen()
    @Serializable
    data class RadioPlayer(val radioStation: RadioStation) : Screen()
    @Serializable
    data class RadioListByCountry(val radioStation: Country) : Screen()
    @Serializable
    data class RadioListByLanguage(val language: Language) : Screen()
}