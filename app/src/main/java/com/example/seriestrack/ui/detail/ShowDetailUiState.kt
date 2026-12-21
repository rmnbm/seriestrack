package com.example.seriestrack.ui.detail

import com.example.seriestrack.data.model.ShowDetails

sealed interface ShowDetailUiState {
    data object Loading : ShowDetailUiState

    data class Success(val show: ShowDetails) : ShowDetailUiState

    data object Error : ShowDetailUiState
}
