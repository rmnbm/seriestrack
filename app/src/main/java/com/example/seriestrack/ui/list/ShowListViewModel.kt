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

    private var loadJob: Job? = null

    init {
        loadFirstPage()
    }

    fun retry() {
        loadFirstPage()
    }

    private fun loadFirstPage() {
        // Ignore the request while a load is already running, to avoid duplicate calls.
        if (loadJob?.isActive == true) return

        _uiState.value = ShowListUiState.Loading
        loadJob = viewModelScope.launch {
            repository.getPopular(page = 1)
                .onSuccess { response ->
                    // Two shows with the same id would crash the grid, which uses the id as key.
                    _uiState.value = ShowListUiState.Success(response.tvShows.distinctBy { it.id })
                }
                .onFailure {
                    _uiState.value = ShowListUiState.Error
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
