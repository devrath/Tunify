package com.istudio.tunify.core.model.helpers

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InitialScreenStatesTest {

    @Test
    fun `default state can display screen`() {
        assertTrue(InitialScreenStates().canWeDisplayScreen)
    }

    @Test
    fun `loading state cannot display screen`() {
        assertFalse(InitialScreenStates.Loading.canWeDisplayScreen)
        assertTrue(InitialScreenStates.Loading.isLoading)
    }

    @Test
    fun `offline state cannot display screen`() {
        assertFalse(InitialScreenStates.Offline.canWeDisplayScreen)
        assertTrue(InitialScreenStates.Offline.isConnectivityErrorDisplayed)
    }

    @Test
    fun `error state cannot display screen`() {
        assertFalse(InitialScreenStates.Error.canWeDisplayScreen)
        assertTrue(InitialScreenStates.Error.isGenericErrorDisplayed)
    }

    @Test
    fun `success state can display screen`() {
        assertTrue(InitialScreenStates.Success.canWeDisplayScreen)
    }
}
