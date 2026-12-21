package com.example.seriestrack.ui.list

import com.example.seriestrack.data.model.TvShow

sealed interface ShowListUiState {
    data object Loading : ShowListUiState

    data class Success(
        val shows: List<TvShow>,
        // Search that produced these shows. An empty value means the popular shows.
        val query: String = "",
        val isLoadingNextPage: Boolean = false,
        val isRefreshing: Boolean = false,
        val nextPageFailed: Boolean = false,
        val endReached: Boolean = false
    ) : ShowListUiState

    data object Error : ShowListUiState
}
