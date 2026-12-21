package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

data class ShowListResponse(
    val total: Int = 0,
    val page: Int = 1,
    val pages: Int = 0,
    @SerializedName("tv_shows")
    val tvShows: List<TvShow> = emptyList()
)
