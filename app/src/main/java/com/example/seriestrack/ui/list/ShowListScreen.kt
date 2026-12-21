package com.example.seriestrack.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.seriestrack.R
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.theme.SeriesTrackTheme

@Composable
fun ShowListScreen(
    onShowClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShowListViewModel = viewModel(factory = ShowListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ShowListContent(
        uiState = uiState,
        onShowClick = onShowClick,
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowListContent(
    uiState: ShowListUiState,
    onShowClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(text = stringResource(id = R.string.app_name)) })
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            ShowListUiState.Loading -> LoadingView(modifier = contentModifier)

            ShowListUiState.Error -> ErrorView(
                message = stringResource(id = R.string.list_error_loading),
                onRetry = onRetry,
                modifier = contentModifier
            )

            is ShowListUiState.Success -> ShowGrid(
                shows = uiState.shows,
                onShowClick = onShowClick,
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun ShowGrid(
    shows: List<TvShow>,
    onShowClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = shows, key = { show -> show.id }) { show ->
            ShowCard(
                show = show,
                onClick = { onShowClick(show.permalink) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowListContentPreview() {
    SeriesTrackTheme {
        ShowListContent(
            uiState = ShowListUiState.Success(
                shows = listOf(
                    TvShow(id = 1, name = "The Flash", permalink = "the-flash", network = "The CW", country = "US", status = "Ended"),
                    TvShow(id = 2, name = "Game of Thrones", permalink = "game-of-thrones", network = "HBO", country = "US", status = "Ended"),
                    TvShow(id = 3, name = "Stranger Things", permalink = "stranger-things", network = "Netflix", country = "US", status = "Running"),
                    TvShow(id = 4, name = "Arrow", permalink = "arrow", network = "The CW", country = "US", status = "Ended")
                )
            ),
            onShowClick = {},
            onRetry = {}
        )
    }
}
