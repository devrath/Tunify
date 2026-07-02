package com.istudio.tunify.core.network

import java.util.Locale

object NetworkConstants {
    const val RADIO_BASE_URL = "https://all.api.radio-browser.info/json"
    const val FLAG_BASE_URL = "https://flagcdn.com"

    const val FLAG_SIZE_PATH = "w320"
    val COUNTRY_CODE: String
        get() = Locale.getDefault().country
}