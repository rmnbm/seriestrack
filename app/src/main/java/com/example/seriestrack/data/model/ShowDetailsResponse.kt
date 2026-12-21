package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

data class ShowDetailsResponse(
    @SerializedName("tvShow")
    val tvShow: ShowDetails? = null
)
