package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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
    val tabs = listOf("All Stations", "Countries", "Languages")
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {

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
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search stations") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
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
                    isSearching = !isSearching
                    if (!isSearching) searchQuery = ""
                }) {
                    Icon(
                        imageVector = if (isSearching) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Toggle Search"
                    )
                }

                IconButton(onClick = { isMenuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu"
                    )
                }

                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Refresh") },
                        onClick = {
                            isMenuExpanded = false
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
                    // TODO: Pass searchQuery if filtering required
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
