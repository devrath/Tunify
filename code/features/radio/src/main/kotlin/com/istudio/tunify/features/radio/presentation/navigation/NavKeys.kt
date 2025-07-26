package com.istudio.tunify.features.radio.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.istudio.tunify.core.model.RadioStation
import kotlinx.serialization.Serializable

@Serializable
data object RadioListScreenNavKey: NavKey

@Serializable
data class PlayerScreenNavKey(val radioStation: RadioStation): NavKey