package com.example.seriestrack.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.seriestrack.R
import com.example.seriestrack.data.model.Countdown
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import java.util.Locale

private const val EPISODATE_URL = "https://www.episodate.com/"

@Composable
fun ShowDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShowDetailViewModel = viewModel(factory = ShowDetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ShowDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDetailContent(
    uiState: ShowDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    if (uiState is ShowDetailUiState.Success) {
                        Text(
                            text = uiState.show.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                // The back button stays available while loading and on error.
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = stringResource(id = R.string.detail_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        // Fade from the loading indicator to the sheet or to the error.
        AnimatedContent(
            targetState = uiState,
            contentKey = { state -> state::class },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.padding(innerPadding),
            label = "show_detail_content"
        ) { state ->
            when (state) {
                ShowDetailUiState.Loading -> LoadingView()

                ShowDetailUiState.Error -> ErrorView(
                    message = stringResource(id = R.string.detail_error_loading),
                    onRetry = onRetry
                )

                is ShowDetailUiState.Success -> ShowDetailBody(show = state.show)
            }
        }
    }
}

@Composable
private fun ShowDetailBody(
    show: ShowDetails,
    modifier: Modifier = Modifier
) {
    // The whole sheet scrolls in a single LazyColumn, from the image to the episodes.
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            ShowHeader(show = show)
        }
        if (!show.genres.isNullOrEmpty()) {
            item(key = "genres") {
                GenreChips(genres = show.genres)
            }
        }
        if (!show.description.isNullOrBlank()) {
            item(key = "description") {
                ShowDescription(html = show.description)
            }
        }
        if (show.countdown != null) {
            item(key = "next_episode") {
                NextEpisodeCard(countdown = show.countdown)
            }
        }
        val pictures = show.pictures.orEmpty().filter { it.isNotBlank() }.distinct()
        if (pictures.isNotEmpty()) {
            item(key = "pictures") {
                PictureGallery(pictures = pictures)
            }
        }
        episodesSection(episodes = show.episodes.orEmpty())
        item(key = "credit") {
            EpisodateCredit()
        }
    }
}

// The EpisoDate API asks applications to credit the site with a link.
@Composable
private fun EpisodateCredit(modifier: Modifier = Modifier) {
    val text = stringResource(id = R.string.detail_credit)
    val linkColor = MaterialTheme.colorScheme.primary
    val credit = remember(text, linkColor) {
        buildAnnotatedString {
            withLink(
                LinkAnnotation.Url(
                    url = EPISODATE_URL,
                    styles = TextLinkStyles(style = SpanStyle(color = linkColor))
                )
            ) {
                append(text)
            }
        }
    }
    Text(
        text = credit,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}

@Composable
private fun ShowHeader(
    show: ShowDetails,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        AsyncImage(
            model = show.imagePath,
            // The name is displayed below the image, so the image is decorative.
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = show.name, style = MaterialTheme.typography.headlineSmall)
            val origin = listOfNotNull(show.network, show.country, show.status)
                .filter { it.isNotBlank() }
                .joinToString(separator = " · ")
            if (origin.isNotEmpty()) {
                Text(
                    text = origin,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (!show.startDate.isNullOrBlank()) {
                InfoText(text = stringResource(id = R.string.detail_started, show.startDate))
            }
            if (!show.endDate.isNullOrBlank()) {
                InfoText(text = stringResource(id = R.string.detail_ended, show.endDate))
            }
            if (show.runtime != null && show.runtime > 0) {
                InfoText(text = stringResource(id = R.string.detail_runtime, show.runtime))
            }
            val rating = show.rating?.toDoubleOrNull()
            if (rating != null && rating > 0) {
                InfoText(
                    text = stringResource(
                        id = R.string.detail_rating,
                        String.format(Locale.getDefault(), "%.1f", rating)
                    )
                )
            }
        }
    }
}

@Composable
private fun InfoText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
private fun GenreChips(
    genres: List<String>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = genres.distinct(), key = { genre -> genre }) { genre ->
            Surface(
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = genre,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ShowDescription(
    html: String,
    modifier: Modifier = Modifier
) {
    // The description contains HTML: fromHtml removes the tags and decodes the entities.
    val text = remember(html) { AnnotatedString.fromHtml(html.trim()) }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun NextEpisodeCard(
    countdown: Countdown,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(id = R.string.detail_next_episode),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(
                    id = R.string.detail_next_episode_number,
                    countdown.season,
                    countdown.episode
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            if (!countdown.name.isNullOrBlank()) {
                Text(text = countdown.name, style = MaterialTheme.typography.bodyMedium)
            }
            val airDate = remember(countdown.airDate) {
                AirDateFormatter.formatDateTime(countdown.airDate)
            }
            if (airDate != null) {
                Text(text = airDate, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PictureGallery(
    pictures: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(
            text = stringResource(id = R.string.detail_pictures),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(items = pictures, key = { _, url -> url }) { index, url ->
                AsyncImage(
                    model = url,
                    contentDescription = stringResource(
                        id = R.string.detail_picture_description,
                        index + 1,
                        pictures.size
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .height(120.dp)
                        // EpisoDate pictures are 275 x 180 pixels.
                        .aspectRatio(275f / 180f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, modifier = modifier)
}

private fun LazyListScope.episodesSection(episodes: List<Episode>) {
    // Two episodes with the same season and number would share a key and crash the list.
    val seasons = episodes
        .distinctBy { it.season to it.episode }
        .sortedWith(compareBy({ it.season }, { it.episode }))
        .groupBy { it.season }
    if (seasons.isEmpty()) return

    item(key = "episodes_title") {
        SectionTitle(
            text = stringResource(id = R.string.detail_episodes),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
    seasons.forEach { (season, seasonEpisodes) ->
        stickyHeader(key = "season_$season") {
            Text(
                text = stringResource(id = R.string.detail_season, season),
                style = MaterialTheme.typography.titleSmall,
                // Opaque background, so that the episodes do not show through the header.
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(
            items = seasonEpisodes,
            key = { episode -> "episode_${episode.season}_${episode.episode}" }
        ) { episode ->
            EpisodeRow(episode = episode)
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: Episode,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val title = if (episode.name.isNullOrBlank()) {
            stringResource(id = R.string.detail_episode_untitled, episode.episode)
        } else {
            stringResource(id = R.string.detail_episode_title, episode.episode, episode.name)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        val airDate = remember(episode.airDate) { AirDateFormatter.formatDate(episode.airDate) }
        if (airDate != null) {
            Text(
                text = airDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowDetailContentPreview() {
    val show = ShowDetails(
        id = 35624,
        name = "The Flash",
        permalink = "the-flash",
        startDate = "2014-10-07",
        country = "US",
        status = "Ended",
        runtime = 60,
        network = "The CW",
        rating = "9.3028",
        description = "<p>Barry Allen is a <b>police forensic scientist</b>.</p>",
        genres = listOf("Drama", "Action", "Science-Fiction"),
        countdown = Countdown(season = 10, episode = 1, name = "A New World", airDate = "2025-01-01 01:00:00"),
        episodes = listOf(
            Episode(season = 1, episode = 1, name = "Pilot", airDate = "2014-10-08 00:00:00"),
            Episode(season = 1, episode = 2, name = "Fastest Man Alive", airDate = "2014-10-15 00:00:00")
        )
    )
    SeriesTrackTheme {
        ShowDetailContent(
            uiState = ShowDetailUiState.Success(show),
            onBack = {},
            onRetry = {}
        )
    }
}
