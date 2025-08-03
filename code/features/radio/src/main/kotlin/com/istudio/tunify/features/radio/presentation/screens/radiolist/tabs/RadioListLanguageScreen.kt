package com.istudio.tunify.features.radio.presentation.screens.radiolist.tabs

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.paging.compose.collectAsLazyPagingItems
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListLoader
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.RadioStationListRetry
import com.istudio.tunify.features.radio.presentation.screens.radiolist.composables.LanguageCard
import androidx.compose.ui.unit.dp
import androidx.paging.compose.itemKey

@Composable
fun RadioListLanguageScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListScreenVm,
    onLanguageClick: (Language) -> Unit
) {
    val languages = viewModel.languages.collectAsLazyPagingItems()

    when (val state = languages.loadState.refresh) {
        is LoadState.Loading -> {
            TunifyLoader()
        }

        is LoadState.Error -> {
            TunifyErrorScreen(message = state.error.localizedMessage ?: "Unknown error") {
                languages.retry()
            }
        }

        is LoadState.NotLoading -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = modifier.fillMaxSize()
            ) {
                items(
                    count = languages.itemCount,
                    key = languages.itemKey { it.name }
                ) { index ->
                    languages[index]?.let { language ->
                        LanguageCard(
                            language = language,
                            onClick = { onLanguageClick(language) }
                        )
                    }
                }

                if (languages.loadState.append is LoadState.Loading) {
                    item(span = { GridItemSpan(2) }) {
                        RadioStationListLoader()
                    }
                }

                if (languages.loadState.append is LoadState.Error) {
                    item(span = { GridItemSpan(2) }) {
                        val message = (languages.loadState.append as LoadState.Error).error.localizedMessage
                        RadioStationListRetry(message = message ?: "Failed to load more")
                    }
                }
            }
        }
    }
}