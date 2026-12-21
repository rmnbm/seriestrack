package com.example.seriestrack.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.seriestrack.data.repository.ShowRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShowListViewModel(
    private val repository: ShowRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val uiState: StateFlow<ShowListUiState> = _uiState.asStateFlow()

    // Text typed in the search field, kept here so that it survives configuration changes.
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Search currently displayed. An empty value means the popular shows.
    private var activeQuery = ""

    private var currentPage = 0
    private var totalPages = 0
    private var loadJob: Job? = null
    private var debounceJob: Job? = null

    init {
        loadFirstPage()
    }

    fun retry() {
        loadFirstPage()
    }

    fun onQueryChange(text: String) {
        _query.value = text
        // Live search: wait until the user stops typing before calling the API.
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            runSearch()
        }
    }

    fun search() {
        // The keyboard search action does not wait for the delay.
        debounceJob?.cancel()
        runSearch()
    }

    private fun runSearch() {
        val text = _query.value.trim()
        if (text.isEmpty()) {
            clearSearch()
            return
        }
        // The same search is already displayed: avoid a second identical call.
        if (text == activeQuery && _uiState.value !is ShowListUiState.Error) return
        activeQuery = text
        restartFromFirstPage()
    }

    fun clearSearch() {
        debounceJob?.cancel()
        _query.value = ""
        if (activeQuery.isEmpty()) return
        activeQuery = ""
        restartFromFirstPage()
    }

    fun refresh() {
        val state = _uiState.value as? ShowListUiState.Success ?: return
        if (state.isRefreshing) return
        // The shows stay displayed while page 1 is loaded again.
        loadJob?.cancel()
        _uiState.value = state.copy(isRefreshing = true, isLoadingNextPage = false)
        loadPage(page = 1, isRefresh = true)
    }

    fun loadNextPage() {
        val state = _uiState.value as? ShowListUiState.Success ?: return
        // A failed page is only requested again through retryNextPage(), to avoid a request loop.
        if (state.nextPageFailed || state.endReached) return
        if (loadJob?.isActive == true) return

        _uiState.value = state.copy(isLoadingNextPage = true)
        loadPage(currentPage + 1)
    }

    fun retryNextPage() {
        val state = _uiState.value as? ShowListUiState.Success ?: return
        _uiState.value = state.copy(nextPageFailed = false)
        loadNextPage()
    }

    private fun loadFirstPage() {
        // Ignore the request while a load is already running, to avoid duplicate calls.
        if (loadJob?.isActive == true) return

        _uiState.value = ShowListUiState.Loading
        loadPage(1)
    }

    private fun restartFromFirstPage() {
        // Cancel the previous request, so that a late response cannot replace the new results.
        loadJob?.cancel()
        _uiState.value = ShowListUiState.Loading
        loadPage(1)
    }

    private fun loadPage(page: Int, isRefresh: Boolean = false) {
        val query = activeQuery
        loadJob = viewModelScope.launch {
            val result = if (query.isEmpty()) {
                repository.getPopular(page)
            } else {
                repository.search(query, page)
            }
            result
                .onSuccess { response ->
                    val previousShows = if (page == 1) {
                        emptyList()
                    } else {
                        (_uiState.value as? ShowListUiState.Success)?.shows.orEmpty()
                    }
                    currentPage = page
                    totalPages = response.pages
                    _uiState.value = ShowListUiState.Success(
                        // A show can appear on two pages, and a duplicate id would crash the grid.
                        shows = (previousShows + response.tvShows).distinctBy { it.id },
                        query = query,
                        endReached = currentPage >= totalPages
                    )
                }
                .onFailure {
                    val state = _uiState.value
                    _uiState.value = if (isRefresh && state is ShowListUiState.Success) {
                        // A failed refresh keeps the shows already displayed.
                        state.copy(isRefreshing = false)
                    } else if (page > 1 && state is ShowListUiState.Success) {
                        // Keep the shows already displayed.
                        state.copy(isLoadingNextPage = false, nextPageFailed = true)
                    } else {
                        ShowListUiState.Error
                    }
                }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MILLIS = 500L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ShowListViewModel(ShowRepository())
            }
        }
    }
}
