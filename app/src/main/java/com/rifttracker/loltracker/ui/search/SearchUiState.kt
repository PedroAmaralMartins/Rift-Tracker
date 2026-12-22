package com.rifttracker.loltracker.ui.search

import com.rifttracker.loltracker.domain.model.RiotRegion
import com.rifttracker.loltracker.domain.model.SummonerProfile

sealed interface SearchUiState {

    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data object Empty : SearchUiState

    data class Success(
        val data: SummonerProfile,
        val region: RiotRegion,
    ) : SearchUiState

    data class Error(val message: String) : SearchUiState
}
