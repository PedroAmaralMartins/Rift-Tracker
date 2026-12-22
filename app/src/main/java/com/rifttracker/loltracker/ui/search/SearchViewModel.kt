package com.rifttracker.loltracker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rifttracker.loltracker.core.result.ApiResult
import com.rifttracker.loltracker.domain.model.RecentSearch
import com.rifttracker.loltracker.domain.model.RiotRegion
import com.rifttracker.loltracker.domain.repository.RecentSearchRepository
import com.rifttracker.loltracker.domain.repository.SummonerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SearchViewModel(
    private val summonerRepository: SummonerRepository,
    private val recentSearchRepository: RecentSearchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    val recentSearches: StateFlow<List<RecentSearch>> =
        recentSearchRepository.observeRecent()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList(),
            )

    fun search(riotId: String, region: RiotRegion = RiotRegion.DEFAULT) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = SearchUiState.Loading

            val parts = riotId.split("#")
            val gameName = parts.getOrNull(0)?.trim().orEmpty()
            val tagLine = parts.getOrNull(1)?.trim().orEmpty()

            when (val result = summonerRepository.getSummonerByRiotId(gameName, tagLine, region)) {
                is ApiResult.Success -> {
                    val profile = result.data
                    coroutineScope {
                        val iconDeferred = async {
                            (summonerRepository.getProfileIconUrl(profile.profileIconId)
                                as? ApiResult.Success)?.data
                        }
                        val rankDeferred = async {
                            (summonerRepository.getSoloRank(profile.puuid, region)
                                as? ApiResult.Success)?.data
                        }

                        val rank = rankDeferred.await()
                        recentSearchRepository.save(
                            riotId = "${profile.gameName}#${profile.tagLine}",
                            profileIconUrl = iconDeferred.await(),
                            rankTier = rank?.tier,
                            rankDivision = rank?.division,
                            region = region.name,
                        )
                    }
                    _uiState.value = SearchUiState.Success(result.data, region)
                }

                is ApiResult.NotFound -> {
                    _uiState.value = SearchUiState.Empty
                }

                is ApiResult.Error -> {
                    _uiState.value = SearchUiState.Error(result.message)
                }
            }
        }
    }

    fun onRetry() {
        _uiState.value = SearchUiState.Idle
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
