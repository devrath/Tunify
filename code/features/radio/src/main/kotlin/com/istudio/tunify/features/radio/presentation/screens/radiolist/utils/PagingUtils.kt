@file:OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)

package com.istudio.tunify.features.radio.presentation.screens.radiolist.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.*
import com.istudio.tunify.core.common.TunifyConstants.SEARCH_QUERY_DEBOUNCE_TIME_MILLIS
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview

/**
 * Encapsulates a paged search section.
 * - items: the PagingData stream (StateFlow so it works nicely with stateIn)
 * - isManualFetchRunning: true after triggerManualFetch() until the next emission arrives
 * - triggerManualFetch(): flips the manual flag; optionally re-fetches (see prefetchOnManualTrigger)
 */
data class PagedSearchResource<T : Any>(
    val items: StateFlow<PagingData<T>>,
    val isManualFetchRunning: StateFlow<Boolean>,
    val triggerManualFetch: () -> Unit
)

/**
 * Build a debounced, cached, stateful paged search resource.
 *
 * @param queryFlow The text query flow driving searches.
 * @param debounceMs Debounce applied to the query.
 * @param refetchOnManualTrigger If true, calling triggerManualFetch() will re-run the fetch
 *                               even when the query hasn’t changed.
 * @param fetch Function that maps a query string to a Flow<PagingData<T>> (usually your UseCase).
 */
fun <T : Any> ViewModel.buildPagedSearchResource(
    queryFlow: StateFlow<String>,
    debounceMs: Long = SEARCH_QUERY_DEBOUNCE_TIME_MILLIS,
    refetchOnManualTrigger: Boolean = false,
    fetch: (String) -> Flow<PagingData<T>>
): PagedSearchResource<T> {
    val manual = MutableStateFlow(false)
    val refreshKey = MutableStateFlow(0) // used only when prefetchOnManualTrigger = true

    val drivingQuery: Flow<String> =
        if (refetchOnManualTrigger) {
            combine(queryFlow.debounce(debounceMs), refreshKey) { q, _ -> q }
        } else {
            queryFlow.debounce(debounceMs)
        }

    val items: StateFlow<PagingData<T>> = drivingQuery
        .flatMapLatest(fetch)
        .cachedIn(viewModelScope)
        .onEach { manual.value = false }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    val trigger = {
        manual.value = true
        if (refetchOnManualTrigger) {
            refreshKey.value += 1
        }
    }

    return PagedSearchResource(
        items = items,
        isManualFetchRunning = manual,
        triggerManualFetch = trigger
    )
}