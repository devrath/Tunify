package com.istudio.tunify.features.radio.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreen

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(RadioListScreenNavKey)

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        entryDecorators = decorators(),
        entryProvider = { key -> entryProvider(key, backStack) },
    )
}


private fun entryProvider(
    key: NavKey,
    backStack: NavBackStack
): NavEntry<NavKey> = when (key) {
    is RadioListScreenNavKey -> {
        NavEntry(key = key) { RadioListScreen { backStack.add(PlayerScreenNavKey(it)) } }
    }

    is PlayerScreenNavKey -> {
        NavEntry(key = key) { PlayerScreen(radioStation = key.radioStation) }
    }

    else -> throw RuntimeException("Invalid NavKey.")
}

@Composable
private fun decorators() = listOf(
    rememberSavedStateNavEntryDecorator(),
    rememberViewModelStoreNavEntryDecorator(),
    rememberSceneSetupNavEntryDecorator()
)