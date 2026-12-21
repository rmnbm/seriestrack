package com.example.seriestrack.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ShowList

@Serializable
data class ShowDetail(val permalink: String)