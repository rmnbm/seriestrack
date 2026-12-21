package com.example.seriestrack.data.repository

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.remote.EpisodateApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ShowRepositoryTest {

    private class FakeEpisodateApi(
        private val onPopular: suspend (Int) -> ShowListResponse = { ShowListResponse() },
        private val onSearch: suspend (String, Int) -> ShowListResponse = { _, _ -> ShowListResponse() },
        private val onDetails: suspend (String) -> ShowDetailsResponse = { ShowDetailsResponse() }
    ) : EpisodateApi {
        override suspend fun getPopular(page: Int): ShowListResponse = onPopular(page)
        override suspend fun search(query: String, page: Int): ShowListResponse = onSearch(query, page)
        override suspend fun getDetails(permalink: String): ShowDetailsResponse = onDetails(permalink)
    }

    @Test
    fun getPopular_returnsSuccess() = runTest {
        val expected = ShowListResponse(
            total = 1,
            page = 1,
            pages = 1,
            tvShows = listOf(TvShow(id = 1, name = "Arrow", permalink = "arrow"))
        )
        val repository = ShowRepository(FakeEpisodateApi(onPopular = { expected }))

        val result = repository.getPopular(1)

        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
    }

    @Test
    fun search_returnsFailureOnNetworkError() = runTest {
        val repository = ShowRepository(
            FakeEpisodateApi(onSearch = { _, _ -> throw IOException("No network") })
        )

        val result = repository.search("arrow", 1)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun getDetails_returnsFailureWhenShowNotFound() = runTest {
        val repository = ShowRepository(
            FakeEpisodateApi(onDetails = { ShowDetailsResponse(tvShow = null) })
        )

        val result = repository.getDetails("unknown-show")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is NoSuchElementException)
    }

    @Test
    fun getDetails_returnsSuccessWhenShowFound() = runTest {
        val show = ShowDetails(id = 29560, name = "Arrow", permalink = "arrow")
        val repository = ShowRepository(
            FakeEpisodateApi(onDetails = { ShowDetailsResponse(tvShow = show) })
        )

        val result = repository.getDetails("arrow")

        assertTrue(result.isSuccess)
        assertEquals(show, result.getOrNull())
    }

    @Test(expected = CancellationException::class)
    fun getPopular_rethrowsCancellationException() = runTest {
        val repository = ShowRepository(
            FakeEpisodateApi(onPopular = { throw CancellationException("Cancelled") })
        )

        repository.getPopular(1)
    }
}