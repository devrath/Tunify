package com.istudio.tunify.features.radio.domain

import androidx.paging.PagingData
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FetchAllPagedStationsByLanguageUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    operator fun invoke(languageName: String): Flow<PagingData<RadioStation>> {
        return repository.getPagedRadioStationsByLanguage(languageName)
    }
}