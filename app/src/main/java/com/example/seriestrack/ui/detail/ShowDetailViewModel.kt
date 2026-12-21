package com.example.seriestrack.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.navigation.ShowDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShowDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ShowRepository
) : ViewModel() {

    // The permalink comes from the navigation route: the screen does not pass it.
    private val permalink: String = savedStateHandle.toRoute<ShowDetail>().permalink

    private val _uiState = MutableStateFlow<ShowDetailUiState>(ShowDetailUiState.Loading)
    val uiState: StateFlow<ShowDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadDetails()
    }

    fun retry() {
        loadDetails()
    }

    private fun loadDetails() {
        // Ignore the request while a load is already running, to avoid duplicate calls.
        if (loadJob?.isActive == true) return

        _uiState.value = ShowDetailUiState.Loading
        loadJob = viewModelScope.launch {
            repository.getDetails(permalink)
                .onSuccess { show -> _uiState.value = ShowDetailUiState.Success(show) }
                .onFailure { _uiState.value = ShowDetailUiState.Error }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ShowDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = ShowRepository()
                )
            }
        }
    }
}
