@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.model.helpers.InitialScreenStates
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.AnimatedRadioTitle
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListAllScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListCountryScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListDiscoverScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListFavouritesScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListLanguageScreen
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioTabHostScreen(
    radioListVm: RadioListScreenVm,
    discoverVm: DiscoverScreenVm,
    isPlaying: Boolean,
    isBuffering: Boolean,
    currentPlayingStation: RadioStation?,
    onStationSelected: (RadioStation) -> Unit,
    onCountrySelected: (Country) -> Unit,
    onLanguageSelected: (Language) -> Unit
) {
    val tabItems = listOf(
        TabItem(Icons.Filled.Radio, stringResource(id = R.string.str_all_stations)),
        TabItem(Icons.Filled.Whatshot, stringResource(id = R.string.str_discover)),
        TabItem(Icons.Filled.Public, stringResource(id = R.string.str_countries)),
        TabItem(Icons.Filled.Language, stringResource(id = R.string.str_languages)),
        TabItem(Icons.Filled.Favorite, stringResource(id = R.string.str_favourites))
    )


    val selectedTabIndex = remember { mutableIntStateOf(0) }

    val isSearching by radioListVm.isSearching.collectAsState()
    val searchQuery by radioListVm.searchQuery.collectAsState()
    val isMenuExpanded by radioListVm.isMenuExpanded.collectAsState()

    val initialScreenState = remember { MutableStateFlow(InitialScreenStates()) }

    // Focus helpers
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    // Auto focus when entering search
    LaunchedEffect(isSearching) {
        if (isSearching) focusRequester.requestFocus() else focusManager.clearFocus()
    }
    // Back exits search first
    BackHandler(enabled = isSearching) { radioListVm.resetSearchState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 0.dp)
    ) {
        // ALWAYS visible: Top bar with search field/title
        CenterAlignedTopAppBar(
            navigationIcon = {
                Icon(
                    painter = painterResource(
                        id = com.istudio.tunify.core.presentation.designsystem.R.mipmap.ic_launcher
                    ),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .size(32.dp),
                    tint = Color.Unspecified
                )
            },
            title = {
                if (isSearching) {
                    val keyboardController = LocalSoftwareKeyboardController.current

                    TextField(
                        value = searchQuery,
                        onValueChange = { radioListVm.updateSearchQuery(it) },
                        placeholder = { Text("Search") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp)
                            .focusRequester(focusRequester),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                radioListVm.updateSearchQuery(searchQuery)
                                keyboardController?.hide()
                                // do NOT forcibly hide keyboard; user may continue editing
                            }
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = MaterialTheme.colorScheme.surface
                        )
                    )
                } else {
                    AnimatedRadioTitle(
                        text = stringResource(com.istudio.tunify.core.player.R.string.app_name),
                        isPlaying = true, // set from your player state
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                }
            },
            actions = {
                IconButton(onClick = { radioListVm.toggleSearch() }) {
                    Icon(
                        imageVector = if (isSearching) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Toggle Search"
                    )
                }
            },
        )

        // ALWAYS visible: tabs
        TabRow(selectedTabIndex = selectedTabIndex.intValue) {
            tabItems.forEachIndexed { index, item ->
                val selected = selectedTabIndex.intValue == index
                Tab(
                    selected = selected,
                    onClick = {
                        selectedTabIndex.intValue = index
                        radioListVm.onTabSelected(index)
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label, // a11y label
                            tint = if (selected)
                                MaterialTheme.colorScheme.onSurface
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        // Content area — RadioListAllScreen still controls loading/error internally
        when (selectedTabIndex.intValue) {
            0 -> RadioListAllScreen(
                viewModel = radioListVm,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                currentPlayingStation = currentPlayingStation,
                onStationClick = onStationSelected,
                initialScreenStates = {
                    initialScreenState.value = it
                } // keep this for the list area ONLY
            )

            1 -> RadioListDiscoverScreen(
                viewModel = discoverVm,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                currentPlayingStation = currentPlayingStation,
                onStationClick = onStationSelected
            )

            2 -> RadioListCountryScreen(
                viewModel = radioListVm,
                onCountryClick = onCountrySelected
            )

            3 -> RadioListLanguageScreen(
                viewModel = radioListVm,
                onLanguageClick = onLanguageSelected
            )

            4 -> RadioListFavouritesScreen(
                viewModel = radioListVm,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                currentPlayingStation = currentPlayingStation,
                onStationClick = onStationSelected,
                areStationsLoading = { /* optional hook */ }
            )
        }
    }
}

private data class TabItem(val icon: ImageVector, val label: String)

