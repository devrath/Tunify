package com.istudio.tunify.core.model.helpers

data class InitialScreenStates(
    val isLoading: Boolean = false,
    val isConnectivityErrorDisplayed: Boolean = false,
    val isGenericErrorDisplayed: Boolean = false,
) {
    val canWeDisplayScreen: Boolean
        get() = !isLoading && !isConnectivityErrorDisplayed && !isGenericErrorDisplayed

    companion object {
        val Offline = InitialScreenStates(isConnectivityErrorDisplayed = true)
        val Loading = InitialScreenStates(isLoading = true)
        val Error = InitialScreenStates(isGenericErrorDisplayed = true)
        val Success = InitialScreenStates()
    }
}