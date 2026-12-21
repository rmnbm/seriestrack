package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

data class ShowDetails(
    val id: Int,
    val name: String,
    val permalink: String,
    val url: String? = null,
    val description: String? = null,
    @SerializedName("description_source")
    val descriptionSource: String? = null,
    @SerializedName("start_date")
    val startDate: String? = null,
    @SerializedName("end_date")
    val endDate: String? = null,
    val country: String? = null,
    val status: String? = null,
    val runtime: Int? = null,
    val network: String? = null,
    @SerializedName("youtube_link")
    val youtubeLink: String? = null,
    @SerializedName("image_path")
    val imagePath: String? = null,
    @SerializedName("image_thumbnail_path")
    val imageThumbnailPath: String? = null,
    val rating: String? = null,
    @SerializedName("rating_count")
    val ratingCount: Int? = null,
    val countdown: Countdown? = null,
    val genres: List<String>? = null,
    val pictures: List<String>? = null,
    val episodes: List<Episode>? = null
)

data class Countdown(
    val season: Int,
    val episode: Int,
    val name: String? = null,
    @SerializedName("air_date")
    val airDate: String? = null
)

data class Episode(
    val season: Int,
    val episode: Int,
    val name: String? = null,
    @SerializedName("air_date")
    val airDate: String? = null
)
