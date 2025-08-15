package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UpdateFavouriteUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    suspend operator fun invoke(isFavourite: Boolean, radioStation: RadioStation) {
        return repository.setFavouriteUseCase(isFavourite, radioStation)
    }
}