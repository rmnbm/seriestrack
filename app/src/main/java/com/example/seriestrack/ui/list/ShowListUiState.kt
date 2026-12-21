package com.example.seriestrack.ui.list

import com.example.seriestrack.data.model.TvShow

sealed interface ShowListUiState {
    data object Loading : ShowListUiState

    data class Success(val shows: List<TvShow>) : ShowListUiState

    data object Error : ShowListUiState
}
