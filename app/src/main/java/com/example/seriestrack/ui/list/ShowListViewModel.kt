package com.example.seriestrack.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.seriestrack.data.repository.ShowRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShowListViewModel(
    private val repository: ShowRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val uiState: StateFlow<ShowListUiState> = _uiState.asStateFlow()

    private var currentPage = 0
    private var totalPages = 0
    private var loadJob: Job? = null

    init {
        loadFirstPage()
    }

    fun retry() {
        loadFirstPage()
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

    private fun loadPage(page: Int) {
        loadJob = viewModelScope.launch {
            repository.getPopular(page)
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
                        endReached = currentPage >= totalPages
                    )
                }
                .onFailure {
                    val state = _uiState.value
                    _uiState.value = if (page > 1 && state is ShowListUiState.Success) {
                        // Keep the shows already displayed.
                        state.copy(isLoadingNextPage = false, nextPageFailed = true)
                    } else {
                        ShowListUiState.Error
                    }
                }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ShowListViewModel(ShowRepository())
            }
        }
    }
}
