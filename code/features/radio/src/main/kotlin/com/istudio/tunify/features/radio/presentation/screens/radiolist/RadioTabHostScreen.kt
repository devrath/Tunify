package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListAllScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListCountryScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs.RadioListLanguageScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioTabHostScreen(
    radioListVm: RadioListScreenVm,
    isPlaying: Boolean,
    isBuffering: Boolean,
    currentPlayingStation: RadioStation?,
    onStationSelected: (RadioStation) -> Unit,
    onCountrySelected: (Country) -> Unit,
    onLanguageSelected: (Language) -> Unit
) {
    val tabs = listOf(
        stringResource(id = R.string.str_all_stations),
        stringResource(id = R.string.str_countries),
        stringResource(id = R.string.str_languages)
    )
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    val isSearching by radioListVm.isSearching.collectAsState()
    val searchQuery by radioListVm.searchQuery.collectAsState()
    val isMenuExpanded by radioListVm.isMenuExpanded.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(top = 0.dp)) {
        CenterAlignedTopAppBar(
            navigationIcon = {
                Icon(
                    painter = painterResource(id = com.istudio.tunify.core.presentation.designsystem.R.mipmap.ic_launcher),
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
                        onValueChange = {  radioListVm.updateSearchQuery(it)},
                        placeholder = { Text("Search") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = {
                                        keyboardController?.hide()
                                        radioListVm.resetSearchState()
                                    }
                                )
                            },
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                // Handle search action here if needed
                                radioListVm.updateSearchQuery(searchQuery)
                                keyboardController?.hide()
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
                    Text(
                        text = "Radio",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            },
            actions = {
                IconButton(onClick = {
                    radioListVm.toggleSearch()
                }) {
                    Icon(
                        imageVector = if (isSearching) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Toggle Search"
                    )
                }

                IconButton(onClick = { radioListVm.setMenuExpanded(true) }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu"
                    )
                }

                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = {radioListVm.setMenuExpanded(false) }
                ) {
                    DropdownMenuItem(
                        text = { Text("Refresh") },
                        onClick = {
                            radioListVm.setMenuExpanded(false)
                            //radioListVm.refreshAll()
                        }
                    )
                }
            }
        )

        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                        radioListVm.resetSearchState()
                        radioListVm.onTabSelected(index)
                    },
                    text = { Text(title) }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> RadioListAllScreen(
                    viewModel = radioListVm,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    currentPlayingStation = currentPlayingStation,
                    onStationClick = onStationSelected
                )
                1 -> RadioListCountryScreen(
                    viewModel = radioListVm,
                    onCountryClick = onCountrySelected
                )
                2 -> RadioListLanguageScreen(
                    viewModel = radioListVm,
                    onLanguageClick = onLanguageSelected
                )
            }
        }
    }
}
