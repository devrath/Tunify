package com.istudio.tunify.core.model.helpers

data class InitialScreenStates(
    val isLoading: Boolean = false,
    val isConnectivityErrorDisplayed: Boolean = false,
    val isGenericErrorDisplayed: Boolean = false,
) {
    val canWeDisplayScreen: Boolean
        get() = !isLoading && !isConnectivityErrorDisplayed && !isGenericErrorDisplayed

    fun offlineState() : InitialScreenStates {
        return InitialScreenStates(
            isLoading = false,
            isConnectivityErrorDisplayed = true,
            isGenericErrorDisplayed = false
        )
    }

    fun loadingState() : InitialScreenStates {
        return InitialScreenStates(
            isLoading = true,
            isConnectivityErrorDisplayed = false,
            isGenericErrorDisplayed = false
        )
    }

    fun errorState() : InitialScreenStates {
        return InitialScreenStates(
            isLoading = false,
            isConnectivityErrorDisplayed = false,
            isGenericErrorDisplayed = true
        )
    }

    fun successState() : InitialScreenStates {
        return InitialScreenStates(
            isLoading = false,
            isConnectivityErrorDisplayed = false,
            isGenericErrorDisplayed = false
        )
    }
}