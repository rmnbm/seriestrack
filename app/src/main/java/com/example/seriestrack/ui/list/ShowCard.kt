package com.example.seriestrack.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.theme.SeriesTrackTheme

// EpisoDate thumbnails are 250 x 322 pixels.
private const val THUMBNAIL_ASPECT_RATIO = 250f / 322f

@Composable
fun ShowCard(
    show: TvShow,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier) {
        AsyncImage(
            model = show.imageThumbnailPath,
            // The name is displayed below the image, so the image is decorative.
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(THUMBNAIL_ASPECT_RATIO)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = show.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val origin = listOfNotNull(show.network, show.country)
                .filter { it.isNotBlank() }
                .joinToString(separator = " · ")
            if (origin.isNotEmpty()) {
                Text(
                    text = origin,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!show.status.isNullOrBlank()) {
                Text(
                    text = show.status,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowCardPreview() {
    SeriesTrackTheme {
        ShowCard(
            show = TvShow(
                id = 35624,
                name = "The Flash",
                permalink = "the-flash",
                country = "US",
                network = "The CW",
                status = "Ended"
            ),
            onClick = {},
            modifier = Modifier
                .width(180.dp)
                .padding(8.dp)
        )
    }
}
