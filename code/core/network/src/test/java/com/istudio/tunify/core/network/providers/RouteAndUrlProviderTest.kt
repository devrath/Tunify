package com.istudio.tunify.core.network.providers

import com.istudio.tunify.core.network.providers.route.RouteProviderImpl
import com.istudio.tunify.core.network.providers.url.BaseUrlProviderImpl
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteAndUrlProviderTest {

    private val routeProvider = RouteProviderImpl()
    private val baseUrlProvider = BaseUrlProviderImpl()

    @Test
    fun `route provider returns expected paths`() {
        assertEquals("/countries", routeProvider.getCountriesRoute())
        assertEquals("/languages", routeProvider.getLanguagesRoute())
        assertEquals("/stations/search", routeProvider.getStationsRoute())
    }

    @Test
    fun `base url provider returns radio browser host`() {
        assertEquals("https://all.api.radio-browser.info/json", baseUrlProvider.getRadioBaseUrl())
    }
}
