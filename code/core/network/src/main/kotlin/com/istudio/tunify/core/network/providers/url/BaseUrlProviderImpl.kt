package com.istudio.tunify.core.network.providers.url

import javax.inject.Inject

class BaseUrlProviderImpl @Inject constructor() : BaseUrlProvider {
    override fun getRadioBaseUrl() = "https://fi1.api.radio-browser.info/json"
    override fun getFlagBaseUrl() = "https://flagcdn.com/w320"
}