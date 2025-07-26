package com.istudio.tunify.features.radio.presentation.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.window.core.layout.WindowWidthSizeClass
import com.istudio.tunify.core.presentation.ui.TunifyText
import com.istudio.tunify.features.radio.presentation.screens.home.HomeScreen
import com.istudio.tunify.features.radio.presentation.screens.profile.ProfileScreen
import com.istudio.tunify.features.radio.presentation.screens.search.SearchScreen

@Composable
fun RadioMainScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel: RadioMainScreenVm = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    var selectedItemIndex by rememberSaveable { mutableIntStateOf(0) }
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val windowWidthClass = adaptiveInfo.windowSizeClass.windowWidthSizeClass

    NavigationSuiteScaffold(
        modifier = modifier.fillMaxSize(),
        navigationSuiteItems = {
            Screen.entries.forEachIndexed { index, screen ->
                item(
                    selected = index == selectedItemIndex,
                    onClick = { selectedItemIndex = index },
                    icon = {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.title
                        )
                    },
                    label = {
                        TunifyText(
                            text = AnnotatedString(screen.title),
                            style =  MaterialTheme.typography.titleMedium
                        )
                    }
                )
            }
        },
        layoutType = layoutType(windowWidthClass, adaptiveInfo)
    ) {
        when (Screen.entries[selectedItemIndex]) {
            Screen.HOME -> HomeScreen()
            Screen.SEARCH -> SearchScreen()
            Screen.PROFILE -> ProfileScreen()
        }
    }
}

@Composable
private fun layoutType(
    windowWidthClass: WindowWidthSizeClass,
    adaptiveInfo: WindowAdaptiveInfo
) = if (windowWidthClass == WindowWidthSizeClass.EXPANDED) {
    NavigationSuiteType.NavigationDrawer
} else {
    NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
}

enum class Screen(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    SEARCH("Search", Icons.Default.Search),
    PROFILE("Profile", Icons.Default.VerifiedUser),
}