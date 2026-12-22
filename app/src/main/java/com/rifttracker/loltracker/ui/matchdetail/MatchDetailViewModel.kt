package com.rifttracker.loltracker.ui.matchdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rifttracker.loltracker.core.result.ApiResult
import com.rifttracker.loltracker.domain.model.RiotRegion
import com.rifttracker.loltracker.domain.repository.SummonerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatchDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: SummonerRepository
) : ViewModel() {

    private val args: MatchDetailFragmentArgs =
        MatchDetailFragmentArgs.fromSavedStateHandle(savedStateHandle)

    private val region: RiotRegion = RiotRegion.fromName(args.region)

    private val _uiState = MutableStateFlow<MatchDetailUiState>(MatchDetailUiState.Loading)

    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    init {
        loadMatchDetail()
    }

    private fun loadMatchDetail() {
        viewModelScope.launch {
            if (args.matchId.isBlank() || args.puuid.isBlank()) {
                _uiState.value = MatchDetailUiState.Error("Selecione uma partida no perfil para ver os detalhes.")
                return@launch
            }

            _uiState.value = MatchDetailUiState.Loading

            _uiState.value = when (val result =
                repository.getMatchDetail(args.matchId, args.puuid, region)) {
                is ApiResult.Success -> MatchDetailUiState.Success(result.data)
                is ApiResult.NotFound -> MatchDetailUiState.Error("Partida não encontrada")
                is ApiResult.Error -> MatchDetailUiState.Error(result.message)
            }
        }
    }

    fun onRetry() = loadMatchDetail()
}
