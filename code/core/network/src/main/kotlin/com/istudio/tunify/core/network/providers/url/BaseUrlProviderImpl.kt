package com.istudio.tunify.core.network.providers.url

import com.istudio.tunify.core.network.NetworkConstants.FLAG_BASE_URL
import com.istudio.tunify.core.network.NetworkConstants.RADIO_BASE_URL
import javax.inject.Inject

class BaseUrlProviderImpl @Inject constructor() : BaseUrlProvider {
    override fun getRadioBaseUrl() = RADIO_BASE_URL
    override fun getFlagBaseUrl() = FLAG_BASE_URL
}