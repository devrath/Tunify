package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.preferences.service.UserPreferences
import javax.inject.Inject

class SaveLocationToPreferencesUseCase @Inject constructor(
    private val preferences: UserPreferences
) {
    suspend operator fun invoke(data : Pair<Double, Double>) {
        preferences.setLocation(data.first, data.second)
    }
}