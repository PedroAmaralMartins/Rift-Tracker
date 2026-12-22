package com.rifttracker.loltracker.ui.search

import app.cash.turbine.test
import com.rifttracker.loltracker.core.result.ApiResult
import com.rifttracker.loltracker.domain.model.RiotRegion
import com.rifttracker.loltracker.domain.model.SummonerProfile
import com.rifttracker.loltracker.domain.repository.RecentSearchRepository
import com.rifttracker.loltracker.domain.repository.SummonerRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.Runs
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    companion object {
        private const val FAKE_NETWORK_DELAY_MS = 100L
    }

    private lateinit var repository: SummonerRepository
    private lateinit var recentSearchRepository: RecentSearchRepository
    private lateinit var viewModel: SearchViewModel

    private val profile = SummonerProfile(
        puuid = "fake-puuid-12345",
        gameName = "Faker",
        tagLine = "BR1",
        profileIconId = 1,
        summonerLevel = 300L,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        repository = mockk()
        recentSearchRepository = mockk()
        every { recentSearchRepository.observeRecent() } returns flowOf(emptyList())
        coEvery { recentSearchRepository.save(any(), any(), any(), any(), any()) } just Runs
        coEvery { repository.getProfileIconUrl(any()) } returns ApiResult.Error("offline")
        coEvery { repository.getSoloRank(any(), any()) } returns ApiResult.Error("offline")
        viewModel = SearchViewModel(repository, recentSearchRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `A successful search results in the messages Idle, Loading, and Success`() = runTest {
        coEvery {
            repository.getSummonerByRiotId("Faker", "BR1", RiotRegion.BR)
        } coAnswers {
            delay(FAKE_NETWORK_DELAY_MS)
            ApiResult.Success(profile)
        }

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.search("Faker#BR1", RiotRegion.BR)

            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Success(profile, RiotRegion.BR), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Search error results in Idle, Loading, and Error messages`() = runTest {
        coEvery {
            repository.getSummonerByRiotId("Faker", "BR1", RiotRegion.BR)
        } coAnswers {
            delay(FAKE_NETWORK_DELAY_MS)
            ApiResult.Error("Falha de rede")
        }

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.search("Faker#BR1", RiotRegion.BR)

            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Error("Falha de rede"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `A search with a non-existent summoner returns Empty`() = runTest {
        coEvery {
            repository.getSummonerByRiotId("Ninguem", "000", RiotRegion.BR)
        } coAnswers {
            delay(FAKE_NETWORK_DELAY_MS)
            ApiResult.NotFound
        }

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.search("Ninguem#000", RiotRegion.BR)
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Empty, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onRetry returns the state to Idle`() = runTest {
        coEvery {
            repository.getSummonerByRiotId(any(), any(), any())
        } returns ApiResult.Error("Falha de rede")

        viewModel.uiState.test {
            assertEquals(SearchUiState.Idle, awaitItem())

            viewModel.search("Faker#BR1", RiotRegion.BR)
            assertEquals(SearchUiState.Loading, awaitItem())
            assertEquals(SearchUiState.Error("Falha de rede"), awaitItem())

            viewModel.onRetry()
            assertEquals(SearchUiState.Idle, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
