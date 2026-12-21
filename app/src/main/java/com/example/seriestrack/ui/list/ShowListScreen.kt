package com.example.seriestrack.ui.list

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.seriestrack.R
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.theme.SeriesTrackTheme

// The next page is requested when one of the last items of the grid becomes visible.
private const val LOAD_MORE_THRESHOLD = 6
private const val FOOTER_KEY = "footer"

@Composable
fun ShowListScreen(
    onShowClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShowListViewModel = viewModel(factory = ShowListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    ShowListContent(
        uiState = uiState,
        query = query,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::search,
        onClearSearch = viewModel::clearSearch,
        onShowClick = onShowClick,
        onRetry = viewModel::retry,
        onLoadMore = viewModel::loadNextPage,
        onRetryNextPage = viewModel::retryNextPage,
        onRefresh = viewModel::refresh,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowListContent(
    uiState: ShowListUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onShowClick: (String) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryNextPage: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(text = stringResource(id = R.string.app_name)) })
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onClear = onClearSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            // Fade between loading, error and content. Each list (popular shows or one search)
            // has its own key, so a new search gets a new grid that starts at the top,
            // while a new page or a refresh keeps the grid and its scroll position.
            AnimatedContent(
                targetState = uiState,
                contentKey = { state ->
                    when (state) {
                        is ShowListUiState.Success -> "results:${state.query}"
                        else -> state::class
                    }
                },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "show_list_content"
            ) { state ->
                when (state) {
                    ShowListUiState.Loading -> LoadingView()

                    ShowListUiState.Error -> ErrorView(
                        message = stringResource(id = R.string.list_error_loading),
                        onRetry = onRetry
                    )

                    is ShowListUiState.Success -> if (state.shows.isEmpty()) {
                        // An empty result is not an error: there is nothing to retry.
                        EmptyResults()
                    } else {
                        PullToRefreshBox(
                            isRefreshing = state.isRefreshing,
                            onRefresh = onRefresh,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            ShowGrid(
                                state = state,
                                onShowClick = onShowClick,
                                onLoadMore = onLoadMore,
                                onRetryNextPage = onRetryNextPage
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyResults(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(id = R.string.list_empty_results),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(text = stringResource(id = R.string.list_search_placeholder)) },
        leadingIcon = {
            Icon(painter = painterResource(id = R.drawable.ic_search), contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clear),
                        contentDescription = stringResource(id = R.string.list_search_clear)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch()
                focusManager.clearFocus()
            }
        )
    )
}

@Composable
private fun ShowGrid(
    state: ShowListUiState.Success,
    onShowClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetryNextPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()
    val isNearEnd by remember(gridState) {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            layoutInfo.totalItemsCount > 0 &&
                lastVisibleIndex >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
    }
    // The size is part of the key: if a page does not fill the screen,
    // the end stays visible and the next page is still requested.
    LaunchedEffect(isNearEnd, state.shows.size) {
        if (isNearEnd) onLoadMore()
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = state.shows, key = { show -> show.id }) { show ->
            ShowCard(
                show = show,
                onClick = { onShowClick(show.permalink) },
                // Animates the cards when the list changes, for example after a refresh.
                modifier = Modifier.animateItem()
            )
        }
        if (state.isLoadingNextPage || state.nextPageFailed) {
            item(key = FOOTER_KEY, span = { GridItemSpan(maxLineSpan) }) {
                ShowGridFooter(
                    isLoading = state.isLoadingNextPage,
                    onRetry = onRetryNextPage
                )
            }
        }
    }
}

@Composable
private fun ShowGridFooter(
    isLoading: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
            Text(
                text = stringResource(id = R.string.list_loading_more),
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.list_error_next_page),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            TextButton(onClick = onRetry) {
                Text(text = stringResource(id = R.string.common_retry))
            }
        }
    }
}

private val previewShows = listOf(
    TvShow(id = 1, name = "The Flash", permalink = "the-flash", network = "The CW", country = "US", status = "Ended"),
    TvShow(id = 2, name = "Game of Thrones", permalink = "game-of-thrones", network = "HBO", country = "US", status = "Ended"),
    TvShow(id = 3, name = "Stranger Things", permalink = "stranger-things", network = "Netflix", country = "US", status = "Running"),
    TvShow(id = 4, name = "Arrow", permalink = "arrow", network = "The CW", country = "US", status = "Ended")
)

@Preview(showBackground = true)
@Composable
private fun ShowListContentPreview() {
    SeriesTrackTheme {
        ShowListContent(
            uiState = ShowListUiState.Success(shows = previewShows, isLoadingNextPage = true),
            query = "",
            onQueryChange = {},
            onSearch = {},
            onClearSearch = {},
            onShowClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryNextPage = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowListNextPageErrorPreview() {
    SeriesTrackTheme {
        ShowListContent(
            uiState = ShowListUiState.Success(shows = previewShows, nextPageFailed = true),
            query = "",
            onQueryChange = {},
            onSearch = {},
            onClearSearch = {},
            onShowClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryNextPage = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowListEmptyResultsPreview() {
    SeriesTrackTheme {
        ShowListContent(
            uiState = ShowListUiState.Success(shows = emptyList(), endReached = true),
            query = "zzzz",
            onQueryChange = {},
            onSearch = {},
            onClearSearch = {},
            onShowClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryNextPage = {},
            onRefresh = {}
        )
    }
}
