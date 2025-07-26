package com.istudio.tunify.core.network.providers.url

interface BaseUrlProvider {
    fun getRadioBaseUrl(): String
    fun getFlagBaseUrl(): String
}