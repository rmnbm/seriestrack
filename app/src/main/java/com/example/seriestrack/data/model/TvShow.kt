package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

data class TvShow(
    val id: Int,
    val name: String,
    val permalink: String,
    @SerializedName("start_date")
    val startDate: String? = null,
    @SerializedName("end_date")
    val endDate: String? = null,
    val country: String? = null,
    val network: String? = null,
    val status: String? = null,
    @SerializedName("image_thumbnail_path")
    val imageThumbnailPath: String? = null
)
