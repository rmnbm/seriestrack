package com.example.seriestrack.data.repository

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.remote.EpisodateApi
import com.example.seriestrack.data.remote.RetrofitInstance
import kotlinx.coroutines.CancellationException

class ShowRepository(
    private val api: EpisodateApi = RetrofitInstance.api
) {
    suspend fun getPopular(page: Int): Result<ShowListResponse> = safeCall {
        api.getPopular(page)
    }

    suspend fun search(query: String, page: Int): Result<ShowListResponse> = safeCall {
        api.search(query, page)
    }

    suspend fun getDetails(permalink: String): Result<ShowDetails> = safeCall {
        val response = api.getDetails(permalink)
        response.tvShow ?: throw NoSuchElementException("Show not found: $permalink")
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}